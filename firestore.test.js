const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ranger_01";
const BOB_UID = "bob_ranger_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, ts) {
  return {
    userId: uid,
    callsign: "RedTyranno",
    level: 1,
    xp: 0,
    powerCoins: 500,
    morphinCrystals: 120,
    supplyKeys: 3,
    upgradeCores: 5,
    zordAlloys: 4,
    pvpRating: 1000,
    pvpWins: 0,
    passXp: 0,
    passPremiumUnlocked: false,
    claimedPassTiers: [],
    squadIds: ["mmpr_red", "mmpr_green"],
    activeZordId: "zord_dino_megazord",
    clanId: "",
    completedMissions: 0,
    raidAttacksToday: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRanger(uid, rangerId, ts) {
  return {
    userId: uid,
    rangerId,
    unlocked: true,
    shards: 0,
    level: 1,
    stars: 1,
    prestigeLevel: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validZord(uid, zordId, ts) {
  return {
    userId: uid,
    zordId,
    unlocked: true,
    shards: 0,
    level: 1,
    reactorTier: 1,
    chassisTier: 1,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validClan(leaderUid, ts) {
  return {
    name: "Angel Grove Defenders",
    tag: "AGD",
    leaderId: leaderUid,
    memberUids: [leaderUid],
    memberCount: 1,
    raidBossName: "Goldar Colossus",
    raidBossLevel: 1,
    raidBossHp: 5000,
    raidBossMaxHp: 5000,
    totalRaidDamage: 0,
    isPublic: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated access is denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 1000);
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertFails(unauth.collection("pvp_profiles").where("arenaOpen", "==", true).get());
  await assertFails(unauth.collection("leaderboard_entries").where("leaderboardVisible", "==", true).get());
  await assertFails(unauth.collection("clans").where("isPublic", "==", true).get());
});

test("Owner can create and partially update profile, rangers, zords, and pvp logs; cross-user denied", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      powerCoins: 750,
      xp: 120,
      gridCreds: 75,
      unlockedSuitIds: ["suit_mmpr_red_dragon_shield"],
      equippedSuits: { mmpr_red: "suit_mmpr_red_dragon_shield" },
      completedPassActs: ["act_squad_assembly"],
      claimedPassTiers: ["F_1", "F_5", "P_16"],
      missionStars: { camp_ch1_m1: 3, camp_ch1_m2: 2 },
      claimedChapterChests: ["chest_ch1_3"],
      dailyResetKey: "2026-11-21",
      dailyProgress: { campaign_wins: 2, hangar_actions: 1 },
      claimedDailyMissionIds: ["dm_angel_grove_patrol"],
      zordMaterials: { x: 4, y: 2, z: 1 },
      towerProgress: { standard_current: "12", standard_highest: "12" },
      claimedTowerMilestones: ["tower_standard_f50"],
      activeSeasonPassId: "standard_tower",
      passXpByTrack: { general: 450, standard_tower: 920 },
      combatStats: { united_attacks: 5, special_attacks: 8 },
      unlockedCosmeticIds: ["plate_serpentera_eclipse"],
      equippedZordCosmeticId: "zskin_midnight_alloy",
      equippedAbilityVfxId: "vfx_crimson_grid_slash",
      friendUids: [BOB_UID],
      leaderboardOptIn: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Subsequent update when all 46 fields exist must stay well within expression limits
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      powerCoins: 900,
      towerProgress: { standard_current: "13", standard_highest: "13" },
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Deploy Expedition & Story Difficulty selection updates (regression for 1000-expression PERMISSION_DENIED)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      activeExpeditions: { exp_grid_recon: '{"expeditionId":"exp_grid_recon"}' },
      updatedAt: new Date(Date.now() - 700),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      missionSelectedDifficulties: { camp_ch1_m1: "hard" },
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      missionDifficultyClears: ["camp_ch1_m1:hard"],
      codexDiscoveries: { putty_patrol: '{"encounters":3}' },
      bossAdaptationMemory: { goldar: '{"lastMove":"special"}' },
      savedFormations: { "0": '{"slotIndex":0}' },
      activeFormationSlot: 1,
      expeditionGems: 120,
      expeditionPassXp: 480,
      claimedExpeditionPassLevels: ["EP_1", "EP_2"],
      expeditionStats: { total_completed: 2 },
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject invalid expeditionPassXp, missionSelectedDifficulties type, and future updatedAt
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      expeditionPassXp: -1,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      missionSelectedDifficulties: "hard",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      activeExpeditions: { exp_grid_recon: "ok" },
      updatedAt: new Date(Date.now() + 600_000),
    })
  );

  // Full 61-field PlayerProfile creation (worst-case expression count for Kotlin DTO serialization)
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID, ts),
      gridCreds: 0,
      unlockedSuitIds: [],
      equippedSuits: {},
      completedPassActs: [],
      squadFormation: { mmpr_red: 0 },
      colorGems: { red_small: 2 },
      activeCombinedZordId: "",
      missionStars: { camp_ch1_m1: 3 },
      claimedChapterChests: [],
      dailyResetKey: "2026-11-23",
      dailyProgress: {},
      dailyCrystalTrialRuns: {},
      claimedDailyMissionIds: [],
      equippedTitleId: "title_rookie",
      equippedPlateId: "plate_command_steel",
      favoriteRangerId: "mmpr_red",
      totalBattlesWon: 1,
      zordMaterials: { x: 1 },
      towerProgress: {},
      claimedTowerMilestones: [],
      activeSeasonPassId: "general",
      passXpByTrack: { general: 100 },
      combatStats: {},
      unlockedCosmeticIds: [],
      equippedZordCosmeticId: "",
      equippedAbilityVfxId: "",
      friendUids: [],
      leaderboardOptIn: true,
      activeFormationSlot: 0,
      savedFormations: {},
      expeditionGems: 0,
      activeExpeditions: {},
      completedExpeditionCounts: {},
      expeditionPassXp: 0,
      claimedExpeditionPassLevels: [],
      expeditionStats: {},
      missionSelectedDifficulties: {},
      missionDifficultyClears: [],
      codexDiscoveries: {},
      claimedCodexRewards: [],
      bossAdaptationMemory: {},
      specOpsCrystals: 240,
      specOpsWeekKey: "2026-W47",
      specOpsWeeklyClears: { specop_dark_dimension_rift: 1 },
      specOpsDifficultyClears: { "2026-W47:specop_dark_dimension_rift:NIGHTFALL": 1 },
      specOpsChallengeProgress: { "2026-W47:weekly_clears": 1 },
      specOpsClaimedChallenges: ["2026-W47:weekly_clears"],
      specOpsShopPurchases: { spec_shop_ninja_green_unlock: 1 },
      activeMasterId: "",
      committedMasterIds: [],
      completedMasterIds: [],
      masterLevels: {},
      masterXp: {},
      completedMasterChallengeIds: [],
      activeMasterFocusNodes: {},
      claimedMasterRewardIds: [],
      multiZordIds: ["zord_dino_megazord", "zord_dragonzord"],
      equippedInsigniaId: "insignia_morphin_vanguard",
      claimedBattlizerSelections: { battlizer_track_1: "mmpr_red" },
      activityBestStars: { "camp_ch1_m1:normal": 5 },
      activityBestScores: { "camp_ch1_m1:normal": 980 },
      completedCampaignActs: ["act_1"],
      claimedActCompletionRewards: ["act_1_clear"],
      claimedActMilestones: ["act_1_m1"],
      completedActChallenges: ["act_1_ch_1"],
      claimedActChallenges: ["act_1_ch_1"],
      claimedActMasteryRewards: ["act_1_mastery_1"],
      claimedStarMilestones: ["stars_10"],
      expeditionBestStars: { "exp_1": 5 },
      expeditionBestScores: { "exp_1": 940 },
      expeditionLegacyGrades: { "exp_1": "S+" },
    })
  );

  // Subsequent updates to newer multi-Zord, insignia, campaign star, and expedition fields stay under expression limits
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).update({
      multiZordIds: ["zord_dino_megazord", "zord_dragonzord", "zord_white_falcon"],
      equippedInsigniaId: "insignia_zord_commander",
      activityBestStars: { "camp_ch1_m1:normal": 5, "camp_ch1_m2:hard": 4 },
      activityBestScores: { "camp_ch1_m1:normal": 980, "camp_ch1_m2:hard": 870 },
      completedCampaignActs: ["act_1", "act_2"],
      claimedActMilestones: ["act_1_m1", "act_2_m1"],
      claimedStarMilestones: ["stars_10", "stars_25"],
      expeditionBestStars: { "exp_1": 5, "exp_2": 4 },
      expeditionBestScores: { "exp_1": 940, "exp_2": 820 },
      expeditionLegacyGrades: { "exp_1": "S+", "exp_2": "S" },
      updatedAt: new Date(Date.now() - 360),
    })
  );

  // Reject invalid multiZordIds (> 3 or wrong type), invalid equippedInsigniaId, and invalid new map/list types
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      multiZordIds: ["z1", "z2", "z3", "z4"],
      updatedAt: new Date(Date.now() - 355),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      equippedInsigniaId: 123,
      updatedAt: new Date(Date.now() - 355),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      activityBestStars: ["not_a_map"],
      updatedAt: new Date(Date.now() - 355),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      completedCampaignActs: "act_1",
      updatedAt: new Date(Date.now() - 355),
    })
  );

  // Special Ops updates on existing full profile must succeed cleanly and stay under expression limits
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).update({
      specOpsCrystals: 480,
      specOpsWeekKey: "2026-W48",
      specOpsWeeklyClears: { specop_dark_dimension_rift: 2, specop_quantum_breach: 1 },
      specOpsDifficultyClears: { "2026-W48:specop_quantum_breach:HEROIC": 1 },
      specOpsChallengeProgress: { "2026-W48:weekly_clears": 2 },
      specOpsClaimedChallenges: ["2026-W48:weekly_clears"],
      specOpsShopPurchases: { spec_shop_green_samurai_megazord: 1 },
      updatedAt: new Date(Date.now() - 350),
    })
  );

  // Terra Venture Council of Masters: commitMaster, completeMasterChallenge, selectMasterFocusNode, claimMasterReward
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).update({
      activeMasterId: "master_kaku",
      committedMasterIds: ["master_kaku"],
      masterLevels: { master_kaku: 1 },
      updatedAt: new Date(Date.now() - 340),
    })
  );
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).update({
      completedMasterChallengeIds: ["kaku_ch_1"],
      masterXp: { master_kaku: 250 },
      masterLevels: { master_kaku: 3 },
      completedMasterIds: [],
      updatedAt: new Date(Date.now() - 330),
    })
  );
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).update({
      activeMasterFocusNodes: { master_kaku: "kaku_b0_n1" },
      updatedAt: new Date(Date.now() - 320),
    })
  );
  await assertSucceeds(
    bob.collection("users").doc(BOB_UID).update({
      claimedMasterRewardIds: ["kaku_rw_lv10"],
      unlockedCosmeticIds: ["title_shogun_disciple"],
      updatedAt: new Date(Date.now() - 310),
    })
  );

  // Reject invalid Terra Venture Master field types
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      activeMasterId: 123,
      updatedAt: new Date(Date.now() - 305),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      committedMasterIds: "master_kaku",
      updatedAt: new Date(Date.now() - 305),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      masterLevels: ["not_a_map"],
      updatedAt: new Date(Date.now() - 305),
    })
  );

  // Reject negative specOpsCrystals and invalid Special Ops map/list types
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      specOpsCrystals: -1,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      specOpsWeeklyClears: ["not_a_map"],
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bob.collection("users").doc(BOB_UID).update({
      specOpsClaimedChallenges: { not: "a_list" },
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Reject negative gridCreds or invalid missionStars / dailyProgress type
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      gridCreds: -10,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      missionStars: "invalid_type",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      dailyProgress: "not_a_map",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Ghost field & immutable createdAt rejected
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write blocked
  await assertFails(bob.collection("users").doc(ALICE_UID).get());
  await assertFails(bob.collection("users").doc(ALICE_UID).update({ powerCoins: 9999, updatedAt: ts }));

  // Subcollections: rangers, zords, pvp_logs
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_red").set(validRanger(ALICE_UID, "mmpr_red", ts))
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_dino_megazord").set(validZord(ALICE_UID, "zord_dino_megazord", ts))
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").get()
  );
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("rangers").get()
  );
  // Reject explicit 'id' key when @DocumentId is used
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_green").set({
      id: "mmpr_green",
      ...validRanger(ALICE_UID, "mmpr_green", ts),
    })
  );

  // OwnedRanger creation without prestigeLevel & uncapped prestigeLevel updates (P1, P15, P120)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_blue").set({
      userId: ALICE_UID,
      rangerId: "mmpr_blue",
      unlocked: true,
      shards: 0,
      level: 1,
      stars: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_red").update({
      stars: 1,
      prestigeLevel: 1,
      shards: 10,
      updatedAt: new Date(Date.now() - 650),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_red").update({
      prestigeLevel: 15,
      updatedAt: new Date(Date.now() - 640),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_red").update({
      prestigeLevel: 120,
      updatedAt: new Date(Date.now() - 630),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_red").update({
      stars: 6,
      updatedAt: new Date(Date.now() - 620),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_red").update({
      prestigeLevel: -1,
      updatedAt: new Date(Date.now() - 610),
    })
  );
  // Creating a new Ranger with removed gearTier is denied, while legacy docs with gearTier remain updatable
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_yellow").set({
      userId: ALICE_UID,
      rangerId: "mmpr_yellow",
      unlocked: true,
      shards: 0,
      level: 1,
      stars: 1,
      gearTier: 1,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_black").set({
      userId: ALICE_UID,
      rangerId: "mmpr_black",
      unlocked: true,
      shards: 20,
      level: 12,
      stars: 5,
      gearTier: 3,
      createdAt: ts,
      updatedAt: ts,
    });
  });
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("mmpr_black").update({
      level: 13,
      stars: 1,
      prestigeLevel: 1,
      shards: 20,
      updatedAt: new Date(Date.now() - 605),
    })
  );

  // OwnedZord 5-star and prestige upgrades (while keeping legacy docs valid)
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_dino_megazord").update({
      stars: 5,
      prestigeLevel: 120,
      shards: 10,
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_white_falcon").set({
      ...validZord(ALICE_UID, "zord_white_falcon", ts),
      stars: 1,
      prestigeLevel: 0,
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_white_falcon").update({
      stars: 6,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_white_falcon").update({
      prestigeLevel: -1,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // OwnedZord componentLevels upgrades using anatomy-matched component IDs
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_white_falcon").update({
      componentLevels: {
        zord_white_falcon_wings: 3,
        zord_white_falcon_missiles: 2,
      },
      updatedAt: new Date(Date.now() - 350),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_white_falcon").update({
      componentLevels: {
        c1: 1, c2: 1, c3: 1, c4: 1, c5: 1, c6: 1, c7: 1, c8: 1, c9: 1,
      },
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Transformable OwnedZord selectedFormId create, update, and validation
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_robo_racer").set({
      ...validZord(ALICE_UID, "zord_robo_racer", ts),
      selectedFormId: "battle",
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_robo_racer").update({
      selectedFormId: "cruiser",
      updatedAt: new Date(Date.now() - 250),
    })
  );
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_samurai_star").set({
      ...validZord(ALICE_UID, "zord_samurai_star", ts),
      selectedFormId: "chopper",
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_robo_racer").update({
      selectedFormId: 42,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_robo_racer").update({
      selectedFormId: "form_id_way_too_long_exceeding_32_characters_limit",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("PvP profiles enforce owner write and filtered arenaOpen query", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(
    alice.collection("pvp_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "RedTyranno",
      level: 3,
      pvpRating: 1050,
      pvpWins: 2,
      squadIds: ["mmpr_red", "mmpr_green"],
      squadPower: 420,
      activeZordId: "zord_dino_megazord",
      activeZordPower: 310,
      arenaOpen: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Filtered query succeeds
  await assertSucceeds(bob.collection("pvp_profiles").where("arenaOpen", "==", true).get());
  // Unfiltered query fails
  await assertFails(bob.collection("pvp_profiles").get());
  // Bob cannot overwrite Alice's PvP profile
  await assertFails(bob.collection("pvp_profiles").doc(ALICE_UID).update({ pvpRating: 0, updatedAt: ts }));
});

test("Clans support creation, joining, raid damage, respawn, and member-only chat", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(alice.collection("clans").doc("clan_1").set(validClan(ALICE_UID, ts)));

  // Filtered public clan list succeeds; unfiltered fails
  await assertSucceeds(bob.collection("clans").where("isPublic", "==", true).get());
  await assertFails(bob.collection("clans").get());

  // Non-member cannot post chat before joining
  await assertFails(
    bob.collection("clans").doc("clan_1").collection("messages").doc("msg_0").set({
      clanId: "clan_1",
      senderId: BOB_UID,
      senderCallsign: "ShadowSPD",
      text: "Let me in!",
      messageType: "CHAT",
      damageDealt: 0,
      clanIsPublic: true,
      memberUids: [ALICE_UID],
      createdAt: ts,
    })
  );

  // Bob joins public clan
  await assertSucceeds(
    bob.collection("clans").doc("clan_1").update({
      memberUids: [ALICE_UID, BOB_UID],
      memberCount: 2,
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Bob deals Zord raid damage
  await assertSucceeds(
    bob.collection("clans").doc("clan_1").update({
      raidBossHp: 3500,
      totalRaidDamage: 1500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Bob posts raid callout message
  await assertSucceeds(
    bob.collection("clans").doc("clan_1").collection("messages").doc("msg_1").set({
      clanId: "clan_1",
      senderId: BOB_UID,
      senderCallsign: "ShadowSPD",
      text: "Delta Megazord Beam Cannon hit for 1500!",
      messageType: "RAID_STRIKE",
      damageDealt: 1500,
      clanIsPublic: true,
      memberUids: [ALICE_UID, BOB_UID],
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Filtered message query succeeds
  await assertSucceeds(
    alice.collection("clans").doc("clan_1").collection("messages").where("clanIsPublic", "==", true).get()
  );
});

test("Leaderboard entries enforce owner write, bounds, opt-in visibility, and filtered list query", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 2000);

  const validEntry = {
    userId: ALICE_UID,
    callsign: "RedTyranno",
    equippedTitleId: "title_rookie",
    equippedPlateId: "plate_command_steel",
    equippedInsigniaId: "insignia_morphin_vanguard",
    favoriteRangerId: "mmpr_red",
    highestTowerFloor: 50,
    battleTowerScore: 12500,
    bossChallengeScore: 4200,
    rangerCombatPower: 1850,
    seasonalRankScore: 6400,
    leaderboardVisible: true,
    updatedAtMs: Date.now() - 2000,
    updatedAt: ts,
  };

  await assertSucceeds(alice.collection("leaderboard_entries").doc(ALICE_UID).set(validEntry));
  // Owner can upsert and update equippedInsigniaId cleanly
  await assertSucceeds(
    alice.collection("leaderboard_entries").doc(ALICE_UID).set({
      ...validEntry,
      equippedInsigniaId: "insignia_zord_commander",
      highestTowerFloor: 100,
      battleTowerScore: 24500,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      equippedInsigniaId: "",
      updatedAt: new Date(Date.now() - 450),
    })
  );
  // Filtered visible query succeeds for Bob
  await assertSucceeds(
    bob.collection("leaderboard_entries").where("leaderboardVisible", "==", true).get()
  );
  // Unfiltered query denied
  await assertFails(bob.collection("leaderboard_entries").get());
  // Cross-user write denied
  await assertFails(
    bob.collection("leaderboard_entries").doc(ALICE_UID).update({
      highestTowerFloor: 10,
      updatedAt: ts,
    })
  );
  // Bounds enforcement: floor > 250, negative score, oversized/non-string equippedInsigniaId fail
  await assertFails(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      highestTowerFloor: 999,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      battleTowerScore: -5,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      equippedInsigniaId: "insignia_id_that_is_far_longer_than_forty_eight_characters_limit",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      equippedInsigniaId: 42,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  // Opt-out privacy hides document from Bob
  await assertSucceeds(
    alice.collection("leaderboard_entries").doc(ALICE_UID).update({
      leaderboardVisible: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(bob.collection("leaderboard_entries").doc(ALICE_UID).get());
  await assertSucceeds(alice.collection("leaderboard_entries").doc(ALICE_UID).get());
});

test("Alternate Machine/Special Ops weapon equip & passive selection succeed on existing and missing ranger docs and enforce bounds & ownership", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));

  // 1. Equip Auric's Machine Moon Base weapon when users/{uid}/rangers/zeo_auric does NOT yet exist (batch update profile + set ranger)
  const missingDocBatch = alice.batch();
  missingDocBatch.update(alice.collection("users").doc(ALICE_UID), {
    equippedMachineWeapons: { zeo_auric: "weapon_machine_zeo_auric" },
    updatedAt: new Date(Date.now() - 2000),
  });
  missingDocBatch.set(alice.collection("users").doc(ALICE_UID).collection("rangers").doc("zeo_auric"), {
    userId: ALICE_UID,
    rangerId: "zeo_auric",
    unlocked: false,
    shards: 0,
    level: 1,
    stars: 1,
    prestigeLevel: 0,
    weaponRank: 1,
    moveRanks: {},
    equippedAlternateWeaponId: "weapon_machine_zeo_auric",
    selectedMachinePassiveId: "mpassive_zeo_auric_1",
    createdAt: new Date(Date.now() - 2000),
    updatedAt: new Date(Date.now() - 2000),
  });
  await assertSucceeds(missingDocBatch.commit());

  // 2. Select alternate weapon passive on existing ranger doc (atomic batch mirroring GameRepository.selectMachineWeaponPassive)
  const passiveBatch = alice.batch();
  passiveBatch.update(alice.collection("users").doc(ALICE_UID), {
    selectedMachineWeaponPassives: { weapon_machine_zeo_auric: "mpassive_zeo_auric_2" },
    updatedAt: new Date(Date.now() - 1500),
  });
  passiveBatch.update(alice.collection("users").doc(ALICE_UID).collection("rangers").doc("zeo_auric"), {
    selectedMachinePassiveId: "mpassive_zeo_auric_2",
    updatedAt: new Date(Date.now() - 1500),
  });
  await assertSucceeds(passiveBatch.commit());

  // 3. Unequip back to Signature Weapon (empty strings) on existing ranger doc
  const unequipBatch = alice.batch();
  unequipBatch.update(alice.collection("users").doc(ALICE_UID), {
    equippedMachineWeapons: {},
    updatedAt: new Date(Date.now() - 1000),
  });
  unequipBatch.update(alice.collection("users").doc(ALICE_UID).collection("rangers").doc("zeo_auric"), {
    equippedAlternateWeaponId: "",
    selectedMachinePassiveId: "",
    updatedAt: new Date(Date.now() - 1000),
  });
  await assertSucceeds(unequipBatch.commit());

  // 4. Select Challenge Weapon Perks on profile
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      selectedChallengeWeaponPerks: { weapon_machine_zeo_auric: ["perk_1", "perk_2", "perk_3"] },
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // 5. Bounds & type enforcement: non-string or oversized (>96 chars) weaponId/passiveId denied
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("zeo_auric").update({
      equippedAlternateWeaponId: 12345,
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).collection("rangers").doc("zeo_auric").update({
      equippedAlternateWeaponId: "weapon_" + "x".repeat(100),
      updatedAt: new Date(Date.now() - 600),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      equippedMachineWeapons: "not_a_map",
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // 6. Cross-user denial: Bob cannot equip weapons on Alice's ranger
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("rangers").doc("zeo_auric").update({
      equippedAlternateWeaponId: "weapon_machine_zeo_auric",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Legacy zords and pvp_profiles missing createdAt remain updatable; newly added Grid Dungeon, Ledger & Expedition fields validate cleanly", async () => {
  const alice = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bob = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = new Date(Date.now() - 5000);

  await assertSucceeds(alice.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, ts)));

  // Seed legacy OwnedZord and PvpProfile docs missing createdAt
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("zords").doc("zord_zeo_megazord").set({
      userId: ALICE_UID,
      zordId: "zord_zeo_megazord",
      unlocked: true,
      shards: 10,
      level: 5,
      reactorTier: 2,
      chassisTier: 2,
      updatedAt: ts,
    });
    await context.firestore().collection("pvp_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      callsign: "RedTyranno",
      level: 10,
      pvpRating: 1100,
      pvpWins: 5,
      squadIds: ["mmpr_red"],
      squadPower: 900,
      activeZordId: "zord_zeo_megazord",
      activeZordPower: 750,
      arenaOpen: true,
      updatedAt: ts,
    });
  });

  // Owner updates legacy Zord (e.g., Grid Dungeon shard reward or form switch) -> must SUCCEED
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).collection("zords").doc("zord_zeo_megazord").update({
      shards: 25,
      selectedFormId: "battle",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  // Cross-user update on legacy Zord -> must FAIL
  await assertFails(
    bob.collection("users").doc(ALICE_UID).collection("zords").doc("zord_zeo_megazord").update({
      shards: 999,
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Owner updates legacy PvpProfile -> must SUCCEED
  await assertSucceeds(
    alice.collection("pvp_profiles").doc(ALICE_UID).update({
      pvpRating: 1150,
      pvpWins: 6,
      updatedAt: new Date(Date.now() - 800),
    })
  );

  // Full update with all newly added Grid Dungeon, Ledger, Endless Arena, Spec Ops & Expedition fields
  await assertSucceeds(
    alice.collection("users").doc(ALICE_UID).update({
      gridDungeonCredits: 650,
      gridDungeonChestsOpened: 4,
      claimedRewardLedger: ["exp_deploy:exp_turbo_highway:1700000000000", "endless_run_1"],
      unlockedMachineWeaponIds: ["weapon_machine_zeo_red", "weapon_specops_black_saba"],
      gridDungeonChallengeClears: { king_mondo: 2 },
      specOpsMissionWeaponAssignments: { specop_dark_dimension_rift: "weapon_specops_black_saba" },
      endlessArenaBestWave: { solo: 15, squad: 22 },
      gridDungeonPermanentItems: Array.from({ length: 40 }, (_, i) => `perm_item_${i}`),
      gridDungeonDiscoveredSecrets: Array.from({ length: 20 }, (_, i) => `secret_${i}`),
      gridDungeonDiscoveredPuzzles: Array.from({ length: 10 }, (_, i) => `puzzle_${i}`),
      expeditionGems: 320,
      expeditionPassXp: 900,
      activeExpeditions: {},
      completedExpeditionCounts: { exp_turbo_highway: 1 },
      expeditionStats: { total_completed: 1 },
      expeditionBestStars: { "exp_turbo_highway:overdrive": 5 },
      expeditionBestScores: { "exp_turbo_highway:overdrive": 960 },
      dailyResetKey: "2026-12-05",
      dailyProgress: { battles_won: 3, expeditions_completed: 1 },
      combatStats: { wk_2026_W49_battles_won: 3, wk_2026_W49_expeditions: 1 },
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Negative checks on newly added fields
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      gridDungeonCredits: -5,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      claimedRewardLedger: "not_a_list",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    alice.collection("users").doc(ALICE_UID).update({
      endlessArenaBestWave: ["not_a_map"],
      updatedAt: new Date(Date.now() - 400),
    })
  );
});


