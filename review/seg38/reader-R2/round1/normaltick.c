
/* WARNING: Removing unreachable block (ram,0x00010160ac5c) */
/* WARNING: Type propagation algorithm not settling */
/* WARNING: Unknown calling convention -- yet parameter storage is locked */
/* VanillaSystemsRegistration::registerActorNormalTickSystems(EntitySystems&,
   VanillaSystemsRegistration::RegistrationOptions const&) */

void VanillaSystemsRegistration::registerActorNormalTickSystems
               (EntitySystems *param_1,RegistrationOptions *param_2)

{
  ulong uVar1;
  ulong uVar2;
  int iVar3;
  EntitySystems *pEVar4;
  long *plVar5;
  long **pplVar6;
  long ***ppplVar7;
  long ****pppplVar8;
  long *****ppppplVar9;
  char *pcVar10;
  undefined8 *puVar11;
  undefined4 *puVar12;
  void *pvVar13;
  UnderWaterSensingSystem *this;
  long *******ppppppplVar14;
  long ******pppppplVar15;
  undefined8 *******pppppppuVar16;
  LadderResetFallDamageSystem *this_00;
  undefined1 extraout_w1;
  undefined1 extraout_w1_00;
  undefined1 extraout_w1_01;
  undefined1 extraout_w1_02;
  undefined1 extraout_w1_03;
  undefined1 extraout_w1_04;
  undefined1 extraout_w1_05;
  undefined1 extraout_w1_06;
  undefined1 extraout_w1_07;
  undefined1 extraout_w1_08;
  undefined1 extraout_w1_09;
  undefined1 extraout_w1_10;
  undefined1 extraout_w1_11;
  undefined1 extraout_w1_12;
  undefined1 extraout_w1_13;
  undefined1 extraout_w1_14;
  undefined1 extraout_w1_15;
  undefined1 extraout_w1_16;
  undefined1 extraout_w1_17;
  undefined1 extraout_w1_18;
  undefined1 extraout_w1_19;
  undefined1 extraout_w1_20;
  undefined1 extraout_w1_21;
  undefined1 extraout_w1_22;
  RegistrationOptions *pRVar17;
  undefined1 uVar18;
  undefined1 auVar19 [16];
  undefined8 local_1a40 [2];
  char local_1a29;
  long local_1a18;
  long local_1a10;
  long local_1a00;
  long local_19f8;
  long local_19e8;
  long local_19e0;
  long local_19d0;
  long local_19c8;
  long local_19b8;
  long local_19b0;
  long local_19a0;
  long local_1998;
  long *local_1980;
  undefined8 local_1978 [2];
  char local_1961;
  long local_1950;
  long local_1948;
  long local_1938;
  long local_1930;
  long local_1920;
  long local_1918;
  long local_1908;
  long local_1900;
  long local_18f0;
  long local_18e8;
  long local_18d8;
  long local_18d0;
  long *local_18b8;
  undefined8 local_18b0 [2];
  char local_1899;
  long local_1888;
  long local_1880;
  long local_1870;
  long local_1868;
  long local_1858;
  long local_1850;
  long local_1840;
  long local_1838;
  long local_1828;
  long local_1820;
  long local_1810;
  long local_1808;
  long *local_17f0;
  undefined8 local_17e8 [2];
  char local_17d1;
  long local_17c0;
  long local_17b8;
  long local_17a8;
  long local_17a0;
  long local_1790;
  long local_1788;
  long local_1778;
  long local_1770;
  long local_1760;
  long local_1758;
  long local_1748;
  long local_1740;
  long *local_1728;
  undefined8 local_1720 [2];
  char local_1709;
  long local_16f8;
  long local_16f0;
  long local_16e0;
  long local_16d8;
  long local_16c8;
  long local_16c0;
  long local_16b0;
  long local_16a8;
  long local_1698;
  long local_1690;
  long local_1680;
  long local_1678;
  long *local_1660;
  undefined8 local_1658 [2];
  char local_1641;
  long local_1630;
  long local_1628;
  long local_1618;
  long local_1610;
  long local_1600;
  long local_15f8;
  long local_15e8;
  long local_15e0;
  long local_15d0;
  long local_15c8;
  long local_15b8;
  long local_15b0;
  long *local_1598;
  undefined8 local_1590 [2];
  char local_1579;
  long local_1568;
  long local_1560;
  long local_1550;
  long local_1548;
  long local_1538;
  long local_1530;
  long local_1520;
  long local_1518;
  long local_1508;
  long local_1500;
  long local_14f0;
  long local_14e8;
  long *local_14d0;
  undefined8 local_14c8 [2];
  char local_14b1;
  long local_14a0;
  long local_1498;
  long local_1488;
  long local_1480;
  long local_1470;
  long local_1468;
  long local_1458;
  long local_1450;
  long local_1440;
  long local_1438;
  long local_1428;
  long local_1420;
  long *local_1408;
  undefined8 local_1400 [2];
  char local_13e9;
  long local_13d8;
  long local_13d0;
  long local_13c0;
  long local_13b8;
  long local_13a8;
  long local_13a0;
  long local_1390;
  long local_1388;
  long local_1378;
  long local_1370;
  long local_1360;
  long local_1358;
  long *local_1340;
  undefined8 local_1338 [2];
  char local_1321;
  long local_1310;
  long local_1308;
  long local_12f8;
  long local_12f0;
  long local_12e0;
  long local_12d8;
  long local_12c8;
  long local_12c0;
  long local_12b0;
  long local_12a8;
  long local_1298;
  long local_1290;
  long *local_1278;
  undefined8 local_1270 [2];
  char local_1259;
  long local_1248;
  long local_1240;
  long local_1230;
  long local_1228;
  long local_1218;
  long local_1210;
  long local_1200;
  long local_11f8;
  long local_11e8;
  long local_11e0;
  long local_11d0;
  long local_11c8;
  long *local_11b0;
  char *local_11a8;
  undefined8 local_11a0;
  undefined1 *puStack_1198;
  undefined1 local_1190;
  undefined2 local_1188;
  undefined4 *local_1180;
  undefined4 *puStack_1178;
  undefined4 *local_1170;
  long local_1168;
  long lStack_1160;
  undefined8 uStack_1158;
  long lStack_1150;
  long local_1148;
  undefined8 uStack_1140;
  undefined4 *puStack_1138;
  undefined4 *local_1130;
  undefined4 *local_1128;
  long local_1120;
  long lStack_1118;
  undefined8 uStack_1110;
  long local_1108;
  long local_1100;
  undefined8 uStack_10f8;
  code *local_10f0;
  long *local_10e8;
  void *local_10e0;
  undefined8 local_10d8;
  long lStack_10d0;
  undefined1 local_10c8;
  undefined2 local_10c0;
  undefined4 *local_10b8;
  undefined4 *puStack_10b0;
  undefined4 *local_10a8;
  long lStack_10a0;
  long local_1098;
  undefined8 uStack_1090;
  undefined8 *local_1088;
  undefined8 *puStack_1080;
  undefined8 *local_1078;
  undefined4 *puStack_1070;
  undefined4 *local_1068;
  undefined4 *puStack_1060;
  long local_1058;
  long lStack_1050;
  undefined8 local_1048;
  long lStack_1040;
  long local_1038;
  undefined8 uStack_1030;
  code *local_1028;
  long *local_1020;
  undefined8 local_1018 [2];
  char local_1001;
  long local_ff0;
  long local_fe8;
  long local_fd8;
  long local_fd0;
  long local_fc0;
  long local_fb8;
  long local_fa8;
  long local_fa0;
  long local_f90;
  long local_f88;
  long local_f78;
  long local_f70;
  long *local_f58;
  undefined8 local_f50 [2];
  char local_f39;
  long local_f28;
  long local_f20;
  long local_f10;
  long local_f08;
  long local_ef8;
  long local_ef0;
  long local_ee0;
  long local_ed8;
  long local_ec8;
  long local_ec0;
  long local_eb0;
  long local_ea8;
  long *local_e90;
  undefined8 local_e88 [2];
  char local_e71;
  long local_e60;
  long local_e58;
  long local_e48;
  long local_e40;
  long local_e30;
  long local_e28;
  long local_e18;
  long local_e10;
  long local_e00;
  long local_df8;
  long local_de8;
  long local_de0;
  long *local_dc8;
  undefined8 local_dc0 [2];
  char local_da9;
  long local_d98;
  long local_d90;
  long local_d80;
  long local_d78;
  long local_d68;
  long local_d60;
  long local_d50;
  long local_d48;
  long local_d38;
  long local_d30;
  long local_d20;
  long local_d18;
  long *local_d00;
  undefined8 local_cf8 [2];
  char local_ce1;
  long local_cd0;
  long local_cc8;
  long local_cb8;
  long local_cb0;
  long local_ca0;
  long local_c98;
  long local_c88;
  long local_c80;
  long local_c70;
  long local_c68;
  long local_c58;
  long local_c50;
  long *local_c38;
  undefined8 local_c30 [2];
  char local_c19;
  long local_c08;
  long local_c00;
  long local_bf0;
  long local_be8;
  long local_bd8;
  long local_bd0;
  long local_bc0;
  long local_bb8;
  long local_ba8;
  long local_ba0;
  long local_b90;
  long local_b88;
  long *local_b70;
  undefined8 local_b68 [2];
  char local_b51;
  long local_b40;
  long local_b38;
  long local_b28;
  long local_b20;
  long local_b10;
  long local_b08;
  long local_af8;
  long local_af0;
  long local_ae0;
  long local_ad8;
  long local_ac8;
  long local_ac0;
  long *local_aa8;
  undefined8 local_aa0 [2];
  char local_a89;
  long local_a78;
  long local_a70;
  long local_a60;
  long local_a58;
  long local_a48;
  long local_a40;
  long local_a30;
  long local_a28;
  long local_a18;
  long local_a10;
  long local_a00;
  long local_9f8;
  long *local_9e0;
  undefined8 local_9d8 [2];
  char local_9c1;
  long local_9b0;
  long local_9a8;
  long local_998;
  long local_990;
  long local_980;
  long local_978;
  long local_968;
  long local_960;
  long local_950;
  long local_948;
  long local_938;
  long local_930;
  long ******local_918;
  undefined8 *******local_910;
  ulong local_908;
  undefined8 local_900;
  undefined1 local_8f8;
  undefined2 local_8f0;
  long local_8e8;
  long lStack_8e0;
  undefined8 local_8d8;
  long lStack_8d0;
  long local_8c8;
  undefined8 uStack_8c0;
  long local_8b8;
  long lStack_8b0;
  undefined8 local_8a8;
  undefined8 *puStack_8a0;
  undefined8 *local_898;
  undefined8 *puStack_890;
  long local_888;
  long lStack_880;
  undefined8 local_878;
  long lStack_870;
  long local_868;
  undefined8 uStack_860;
  code *local_858;
  long *****local_850;
  char *local_848;
  undefined8 local_840;
  long lStack_838;
  undefined1 local_830;
  undefined2 local_828;
  long local_820;
  long lStack_818;
  undefined8 local_810;
  long lStack_808;
  long local_800;
  undefined8 uStack_7f8;
  long local_7f0;
  long lStack_7e8;
  undefined8 local_7e0;
  undefined8 *puStack_7d8;
  undefined8 *local_7d0;
  undefined8 *puStack_7c8;
  long local_7c0;
  long lStack_7b8;
  undefined8 local_7b0;
  long lStack_7a8;
  long local_7a0;
  undefined8 uStack_798;
  code *local_790;
  long ****local_788;
  undefined8 local_780 [2];
  char local_769;
  long local_758;
  long local_750;
  long local_740;
  long local_738;
  long local_728;
  long local_720;
  long local_710;
  long local_708;
  long local_6f8;
  long local_6f0;
  long local_6e0;
  long local_6d8;
  long ***local_6c0;
  undefined8 local_6b8 [2];
  char local_6a1;
  long local_690;
  long local_688;
  long local_678;
  long local_670;
  long local_660;
  long local_658;
  long local_648;
  long local_640;
  long local_630;
  long local_628;
  long local_618;
  long local_610;
  long **local_5f8;
  undefined8 local_5f0 [2];
  char local_5d9;
  long local_5c8;
  long local_5c0;
  long local_5b0;
  long local_5a8;
  long local_598;
  long local_590;
  long local_580;
  long local_578;
  long local_568;
  long local_560;
  long local_550;
  long local_548;
  long **local_530;
  undefined8 local_528 [2];
  char local_511;
  long local_500;
  long local_4f8;
  long local_4e8;
  long local_4e0;
  long local_4d0;
  long local_4c8;
  long local_4b8;
  long local_4b0;
  long local_4a0;
  long local_498;
  long local_488;
  long local_480;
  long **local_468;
  undefined8 local_460 [2];
  char local_449;
  long local_438;
  long local_430;
  long local_420;
  long local_418;
  long local_408;
  long local_400;
  long local_3f0;
  long local_3e8;
  long local_3d8;
  long local_3d0;
  long local_3c0;
  long local_3b8;
  long **local_3a0;
  undefined8 local_398 [2];
  char local_381;
  long local_370;
  long local_368;
  long local_358;
  long local_350;
  long local_340;
  long local_338;
  long local_328;
  long local_320;
  long local_310;
  long local_308;
  long local_2f8;
  long local_2f0;
  long *local_2d8;
  undefined8 local_2d0 [2];
  char local_2b9;
  long local_2a8;
  long local_2a0;
  long local_290;
  long local_288;
  long local_278;
  long local_270;
  long local_260;
  long local_258;
  long local_248;
  long local_240;
  long local_230;
  long local_228;
  long *******local_210;
  ulong local_208;
  undefined8 local_200;
  long *local_1f8;
  undefined8 local_1f0 [2];
  char local_1d9;
  long local_1c8;
  long local_1c0;
  long local_1b0;
  long local_1a8;
  long local_198;
  long local_190;
  long local_180;
  long local_178;
  long local_168;
  long local_160;
  long local_150;
  long local_148;
  long *local_130;
  char *local_128;
  undefined8 local_120;
  undefined8 uStack_118;
  undefined1 local_110;
  undefined2 local_108;
  undefined8 *local_100;
  undefined8 *puStack_f8;
  undefined8 *local_f0;
  long local_e8;
  long lStack_e0;
  undefined8 uStack_d8;
  long lStack_d0;
  long local_c8;
  undefined8 uStack_c0;
  undefined8 *puStack_b8;
  undefined8 *local_b0;
  undefined8 *local_a8;
  long local_a0;
  long lStack_98;
  undefined8 uStack_90;
  long local_88;
  long local_80;
  undefined8 uStack_78;
  code *local_70;
  
  auVar19 = (*(code *)PTR____chkstk_darwin_10f7e80f0)();
  pRVar17 = auVar19._8_8_;
  pEVar4 = auVar19._0_8_;
  if (pRVar17[1] == (RegistrationOptions)0x1) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x80);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[0xf] = 0;
    plVar5[0xe] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10f8b2df0;
    local_130 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,LocalPlayerComponent>,Read<ActorOwnerComponent>,Write<VanillaClientGameplayComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (&local_128,"VehicleInputSwitchRequestSystem",0x1f,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x90);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xf] = 0;
    plVar5[0xe] = 0;
    plVar5[0x11] = 0;
    plVar5[0x10] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb4db48;
    local_9e0 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,LocalPlayerComponent,PassengerComponent>,Read<StateVectorComponent>,Write<VanillaClientGameplayComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_9d8,"StorePreviousRideStatsSystem",0x1c,5);
    local_130 = local_9e0;
    local_9e0 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_9d8,1);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_938 != 0) {
      local_930 = local_938;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_950 != 0) {
      local_948 = local_950;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_968 != 0) {
      local_960 = local_968;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_980 != 0) {
      local_978 = local_980;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_998 != 0) {
      local_990 = local_998;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_9b0 != 0) {
      local_9a8 = local_9b0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_9c1 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_9d8[0]);
    }
    plVar5 = local_9e0;
    local_9e0 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x100);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0x1d] = 0;
    plVar5[0x1c] = 0;
    plVar5[0x1f] = 0;
    plVar5[0x1e] = 0;
    plVar5[0x19] = 0;
    plVar5[0x18] = 0;
    plVar5[0x1b] = 0;
    plVar5[0x1a] = 0;
    plVar5[0x15] = 0;
    plVar5[0x14] = 0;
    plVar5[0x17] = 0;
    plVar5[0x16] = 0;
    plVar5[0x11] = 0;
    plVar5[0x10] = 0;
    plVar5[0x13] = 0;
    plVar5[0x12] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[0xf] = 0;
    plVar5[0xe] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb8a2b8;
    local_aa8 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,LocalPlayerComponent,MobIsJumpingFlagComponent,BoatFlagComponent,InterpolateMovementNeededComponent>,Read<PassengerComponent,MobFlagComponent,MovementAttributesComponent,VehicleComponent,ActorDataFlagComponent,ActorDataControllingSeatIndexComponent>,Write<>,AddRemove<StopRidingRequestComponent,ExitFromPassengerFlagComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_aa0,"TryExitVehicleSystem",0x14,5);
    local_130 = local_aa8;
    local_aa8 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_aa0,1);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_a00 != 0) {
      local_9f8 = local_a00;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a18 != 0) {
      local_a10 = local_a18;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a30 != 0) {
      local_a28 = local_a30;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a48 != 0) {
      local_a40 = local_a48;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a60 != 0) {
      local_a58 = local_a60;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a78 != 0) {
      local_a70 = local_a78;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a89 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_aa0[0]);
    }
    plVar5 = local_aa8;
    local_aa8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x100);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0x1d] = 0;
  plVar5[0x1c] = 0;
  plVar5[0x1f] = 0;
  plVar5[0x1e] = 0;
  plVar5[0x19] = 0;
  plVar5[0x18] = 0;
  plVar5[0x1b] = 0;
  plVar5[0x1a] = 0;
  plVar5[0x15] = 0;
  plVar5[0x14] = 0;
  plVar5[0x17] = 0;
  plVar5[0x16] = 0;
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0x13] = 0;
  plVar5[0x12] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb83b70;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorRemovedFlagComponent,ActorIsBeingDestroyedFlagComponent,SwitchingVehiclesFlagComponent,IsBeingTeleportedFlagComponent,WasStopRidingServerInitiatedFlagComponent,LocalPlayerComponent,VehicleComponent,DoesServerAuthOnlyDismountFlagComponent>,Read<PassengerComponent,StateVectorComponent,RuntimeIDComponent>,Write<>,AddRemove<SendPacketsComponent,StopRidingRequestComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"ClientInteractStopRidingServerAuthSystem",0x28,5);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x60);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb42f08;
  local_1f8 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<StopRidingRequestComponent>,Read<>,Write<PassengerYRotLimitComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_1f0,"MobResetPassengerYRotLimitSystem",0x20,5);
  local_2d8 = local_1f8;
  local_1f8 = (long *)0x0;
  puVar11 = local_1f0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_2d8,puVar11,1);
  plVar5 = local_2d8;
  uVar18 = SUB81(puVar11,0);
  local_2d8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_150 != 0) {
    local_148 = local_150;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_168 != 0) {
    local_160 = local_168;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_180 != 0) {
    local_178 = local_180;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_198 != 0) {
    local_190 = local_198;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1b0 != 0) {
    local_1a8 = local_1b0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1c8 != 0) {
    local_1c0 = local_1c8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1d9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1f0[0])
    ;
  }
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  ExitVehicleSystem::createSystem
            ((ExitVehicleSystem *)(pRVar17 + 8),(BaseGameVersion *)(ulong)(byte)pRVar17[1],
             (bool)uVar18);
  local_3a0 = (long **)local_2d8;
  local_2d8 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_3a0,local_2d0,1);
  pplVar6 = local_3a0;
  local_3a0 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  if (local_230 != 0) {
    local_228 = local_230;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_248 != 0) {
    local_240 = local_248;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_260 != 0) {
    local_258 = local_260;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_278 != 0) {
    local_270 = local_278;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_290 != 0) {
    local_288 = local_290;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  uVar18 = 0;
  if (local_2a8 != 0) {
    local_2a0 = local_2a8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    uVar18 = extraout_w1;
  }
  if (local_2b9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_2d0[0])
    ;
    uVar18 = extraout_w1_00;
  }
  plVar5 = local_2d8;
  local_2d8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
    uVar18 = extraout_w1_01;
  }
  ActorSetPosSystem::createSystem((ActorSetPosSystem *)(ulong)(byte)pRVar17[1],(bool)uVar18);
  local_468 = local_3a0;
  local_3a0 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_468,local_398,1);
  pplVar6 = local_468;
  local_468 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  if (local_2f8 != 0) {
    local_2f0 = local_2f8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_310 != 0) {
    local_308 = local_310;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_328 != 0) {
    local_320 = local_328;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_340 != 0) {
    local_338 = local_340;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_358 != 0) {
    local_350 = local_358;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_370 != 0) {
    local_368 = local_370;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_381 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_398[0])
    ;
  }
  pplVar6 = local_3a0;
  local_3a0 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x88);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb7f3e8;
  plVar5[0x10] = 0;
  local_468 = (long **)plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<StopRidingRequestComponent>,Read<PassengerComponent,VehicleComponent>,Write<>,AddRemove<RidingPrevIDComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_460,"ActorUpdatePrevRidingIDSystem",0x1d,5);
  local_530 = local_468;
  local_468 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_530,local_460,1);
  pplVar6 = local_530;
  local_530 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  if (local_3c0 != 0) {
    local_3b8 = local_3c0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_3d8 != 0) {
    local_3d0 = local_3d8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_3f0 != 0) {
    local_3e8 = local_3f0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_408 != 0) {
    local_400 = local_408;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_420 != 0) {
    local_418 = local_420;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_438 != 0) {
    local_430 = local_438;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_449 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_460[0])
    ;
  }
  pplVar6 = local_468;
  local_468 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0xa0);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0x13] = 0;
  plVar5[0x12] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb88660;
  local_530 = (long **)plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorIsBeingDestroyedFlagComponent,SwitchingVehiclesFlagComponent,StopRidingRequestComponent>,Read<VehicleComponent,DoesServerAuthOnlyDismountFlagComponent,PassengerComponent,ActorUniqueIDComponent>,Write<>,AddRemove<RemovePassengersComponent,PendingRemovePassengersComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_528,"FlagPassengerRemovalSystem::VehicleExited",0x29,5);
  local_5f8 = local_530;
  local_530 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_5f8,local_528,1);
  pplVar6 = local_5f8;
  local_5f8 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  if (local_488 != 0) {
    local_480 = local_488;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4a0 != 0) {
    local_498 = local_4a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4b8 != 0) {
    local_4b0 = local_4b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4d0 != 0) {
    local_4c8 = local_4d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4e8 != 0) {
    local_4e0 = local_4e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_500 != 0) {
    local_4f8 = local_500;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_511 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_528[0])
    ;
  }
  pplVar6 = local_530;
  local_530 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  pplVar6 = (long **)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0xd8);
  if ((pplVar6 == (long **)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  pplVar6[0x17] = (long *)0x0;
  pplVar6[0x16] = (long *)0x0;
  pplVar6[0x19] = (long *)0x0;
  pplVar6[0x18] = (long *)0x0;
  pplVar6[0x13] = (long *)0x0;
  pplVar6[0x12] = (long *)0x0;
  pplVar6[0x15] = (long *)0x0;
  pplVar6[0x14] = (long *)0x0;
  pplVar6[0xf] = (long *)0x0;
  pplVar6[0xe] = (long *)0x0;
  pplVar6[0x11] = (long *)0x0;
  pplVar6[0x10] = (long *)0x0;
  pplVar6[0xb] = (long *)0x0;
  pplVar6[10] = (long *)0x0;
  pplVar6[0xd] = (long *)0x0;
  pplVar6[0xc] = (long *)0x0;
  pplVar6[7] = (long *)0x0;
  pplVar6[6] = (long *)0x0;
  pplVar6[9] = (long *)0x0;
  pplVar6[8] = (long *)0x0;
  pplVar6[3] = (long *)0x0;
  pplVar6[2] = (long *)0x0;
  pplVar6[5] = (long *)0x0;
  pplVar6[4] = (long *)0x0;
  pplVar6[1] = (long *)0x0;
  *pplVar6 = (long *)0x0;
  *pplVar6 = (long *)&PTR__StrictTickingSystemFunctionAdapter_10fb83af0;
  pplVar6[0x1a] = (long *)0x0;
  local_5f8 = pplVar6;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorRemovedFlagComponent,SwitchingVehiclesFlagComponent,LocalPlayerComponent,StopRidingRequestComponent,DoesServerAuthOnlyDismountFlagComponent,VehicleComponent>,Read<PassengerComponent,StateVectorComponent,RuntimeIDComponent>,Write<>,AddRemove<SendPacketsComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_5f0,"ClientInteractStopRidingClientAuthSystem",0x28,5);
  local_6c0 = (long ***)local_5f8;
  local_5f8 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_6c0,local_5f0,1);
  ppplVar7 = local_6c0;
  local_6c0 = (long ***)0x0;
  if (ppplVar7 != (long ***)0x0) {
    (*(code *)(*ppplVar7)[1])();
  }
  if (local_550 != 0) {
    local_548 = local_550;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_568 != 0) {
    local_560 = local_568;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_580 != 0) {
    local_578 = local_580;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_598 != 0) {
    local_590 = local_598;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_5b0 != 0) {
    local_5a8 = local_5b0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_5c8 != 0) {
    local_5c0 = local_5c8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_5d9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_5f0[0])
    ;
  }
  pplVar6 = local_5f8;
  local_5f8 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  ppplVar7 = (long ***)
             (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                         0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x40);
  if ((ppplVar7 == (long ***)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  ppplVar7[5] = (long **)0x0;
  ppplVar7[4] = (long **)0x0;
  ppplVar7[7] = (long **)0x0;
  ppplVar7[6] = (long **)0x0;
  ppplVar7[1] = (long **)0x0;
  *ppplVar7 = (long **)0x0;
  ppplVar7[3] = (long **)0x0;
  ppplVar7[2] = (long **)0x0;
  *ppplVar7 = (long **)&PTR__StrictTickingSystemFunctionAdapter_10fb7f2e8;
  local_6c0 = ppplVar7;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<StopRidingRequestComponent>,Read<>,Write<>,AddRemove<PassengerComponent,KeepRidingEvenIfTooLargeForVehicleFlagComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_6b8,"ActorClearRidingIDSystem",0x18,5);
  local_788 = (long ****)local_6c0;
  local_6c0 = (long ***)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_788,local_6b8,1);
  pppplVar8 = local_788;
  local_788 = (long ****)0x0;
  if (pppplVar8 != (long ****)0x0) {
    (*(code *)(*pppplVar8)[1])();
  }
  if (local_618 != 0) {
    local_610 = local_618;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_630 != 0) {
    local_628 = local_630;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_648 != 0) {
    local_640 = local_648;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_660 != 0) {
    local_658 = local_660;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_678 != 0) {
    local_670 = local_678;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_690 != 0) {
    local_688 = local_690;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_6a1 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_6b8[0])
    ;
  }
  ppplVar7 = local_6c0;
  local_6c0 = (long ***)0x0;
  if (ppplVar7 != (long ***)0x0) {
    (*(code *)(*ppplVar7)[1])();
  }
  pppplVar8 = (long ****)
              (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                          0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker,0x60);
  if ((pppplVar8 == (long ****)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  pppplVar8[9] = (long ***)0x0;
  pppplVar8[8] = (long ***)0x0;
  pppplVar8[0xb] = (long ***)0x0;
  pppplVar8[10] = (long ***)0x0;
  pppplVar8[5] = (long ***)0x0;
  pppplVar8[4] = (long ***)0x0;
  pppplVar8[7] = (long ***)0x0;
  pppplVar8[6] = (long ***)0x0;
  pppplVar8[1] = (long ***)0x0;
  *pppplVar8 = (long ***)0x0;
  pppplVar8[3] = (long ***)0x0;
  pppplVar8[2] = (long ***)0x0;
  *pppplVar8 = (long ***)&PTR__StrictTickingSystemFunctionAdapter_10fb7f0e8;
  local_788 = pppplVar8;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<StopRidingRequestComponent>,Read<ActorOwnerComponent,LocalPlayerComponent,ActorIsBeingDestroyedFlagComponent,ExitFromPassengerFlagComponent,SwitchingVehiclesFlagComponent>,Write<>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_780,"ActorStopRidingEventSystem::listenerEvent",0x29,5);
  local_850 = (long *****)local_788;
  local_788 = (long ****)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_850,local_780,1);
  ppppplVar9 = local_850;
  local_850 = (long *****)0x0;
  if (ppppplVar9 != (long *****)0x0) {
    (*(code *)(*ppppplVar9)[1])();
  }
  if (local_6e0 != 0) {
    local_6d8 = local_6e0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_6f8 != 0) {
    local_6f0 = local_6f8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_710 != 0) {
    local_708 = local_710;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_728 != 0) {
    local_720 = local_728;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_740 != 0) {
    local_738 = local_740;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_758 != 0) {
    local_750 = local_758;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_769 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_780[0])
    ;
  }
  pppplVar8 = local_788;
  local_788 = (long ****)0x0;
  if (pppplVar8 != (long ****)0x0) {
    (*(code *)(*pppplVar8)[1])();
  }
  ppppplVar9 = (long *****)
               (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                           0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                   mAllocatorAndTracker,0x20);
  if ((ppppplVar9 == (long *****)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  ppppplVar9[1] = (long ****)0x0;
  *ppppplVar9 = (long ****)0x0;
  ppppplVar9[3] = (long ****)0x0;
  ppppplVar9[2] = (long ****)0x0;
  *ppppplVar9 = (long ****)&PTR__StrictTickingSystemFunctionAdapter_10f8fb278;
  local_850 = ppppplVar9;
  pcVar10 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x20);
  if ((pcVar10 == (char *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  lStack_838 = -0x7fffffffffffffe0;
  local_840 = 0x18;
  builtin_strncpy(pcVar10,"ExitVehicleCleanupSystem",0x19);
  local_830 = 8;
  local_828 = 0;
  lStack_818 = 0;
  local_820 = 0;
  lStack_808 = 0;
  local_810 = 0;
  uStack_7f8 = 0;
  local_800 = 0;
  lStack_7e8 = 0;
  local_7f0 = 0;
  puStack_7d8 = (undefined8 *)0x0;
  local_7e0 = 0;
  puStack_7c8 = (undefined8 *)0x0;
  local_7d0 = (undefined8 *)0x0;
  lStack_7b8 = 0;
  local_7c0 = 0;
  lStack_7a8 = 0;
  local_7b0 = 0;
  uStack_798 = 0;
  local_7a0 = 0;
  local_848 = pcVar10;
  puVar11 = (undefined8 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x10);
  if ((puVar11 == (undefined8 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_918 = (long ******)local_850;
  local_7d0 = puVar11 + 2;
  puVar11[1] = 0xfe184424ae2a71e8;
  *puVar11 = 0x132abcc2e88b4c85;
  lStack_7b8 = 0;
  local_7c0 = 0;
  lStack_7a8 = 0;
  local_7b0 = 0;
  uStack_798 = 0;
  local_7a0 = 0;
  local_790 = StrictTickingSystemTraits<StrictExecutionContext<Filter<>,Read<>,Write<>,AddRemove<ActorIsBeingDestroyedFlagComponent,EjectedByActivatorRailFlagComponent,ExitFromPassengerFlagComponent,StopRidingRequestComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
              ::generateDetailedComponentInfo;
  local_850 = (long *****)0x0;
  puStack_7d8 = puVar11;
  puStack_7c8 = local_7d0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
            (*(undefined8 *)(pEVar4 + 0x28),&local_918,&local_848,1);
  pppppplVar15 = local_918;
  local_918 = (long ******)0x0;
  if (pppppplVar15 != (long ******)0x0) {
    (*(code *)(*pppppplVar15)[1])();
  }
  if (lStack_7a8 != 0) {
    local_7a0 = lStack_7a8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_7c0 != 0) {
    lStack_7b8 = local_7c0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_7d8 != (undefined8 *)0x0) {
    local_7d0 = puStack_7d8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_7f0 != 0) {
    lStack_7e8 = local_7f0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_808 != 0) {
    local_800 = lStack_808;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_820 != 0) {
    lStack_818 = local_820;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_838 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_848);
  }
  ppppplVar9 = local_850;
  local_850 = (long *****)0x0;
  if (ppppplVar9 != (long *****)0x0) {
    (*(code *)(*ppppplVar9)[1])();
  }
  if (((byte)pRVar17[1] & 1) == 0) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x90);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xf] = 0;
    plVar5[0xe] = 0;
    plVar5[0x11] = 0;
    plVar5[0x10] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb4dcc8;
    local_b70 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,ServerPlayerComponent>,Read<PlayerPositionModeComponent>,Write<MovementInterpolatorComponent,FallDistanceComponent,StateVectorComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_b68,"TeleportInterpolatorResetSystem",0x1f,5);
    local_130 = local_b70;
    local_b70 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_b68,1);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_ac8 != 0) {
      local_ac0 = local_ac8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_ae0 != 0) {
      local_ad8 = local_ae0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_af8 != 0) {
      local_af0 = local_af8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_b10 != 0) {
      local_b08 = local_b10;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_b28 != 0) {
      local_b20 = local_b28;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_b40 != 0) {
      local_b38 = local_b40;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_b51 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_b68[0]);
    }
    plVar5 = local_b70;
    local_b70 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x90);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb886e0;
  local_c38 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,PlayerComponent>,Read<MovementAbilitiesComponent>,Write<ActorDataFlagComponent,ActorDataDirtyFlagsComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_c30,"FlagPlayersForCollisionSystem",0x1d,5);
  local_130 = local_c38;
  local_c38 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_c30,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_b90 != 0) {
    local_b88 = local_b90;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ba8 != 0) {
    local_ba0 = local_ba8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_bc0 != 0) {
    local_bb8 = local_bc0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_bd8 != 0) {
    local_bd0 = local_bd8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_bf0 != 0) {
    local_be8 = local_bf0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_c08 != 0) {
    local_c00 = local_c08;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_c19 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_c30[0])
    ;
  }
  plVar5 = local_c38;
  local_c38 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x80);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb4dd48;
  local_d00 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,PlayerComponent>,Read<PlayerPositionModeComponent>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_cf8,"TeleportPositionModeEventSystem",0x1f,5);
  local_130 = local_d00;
  local_d00 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_cf8,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_c58 != 0) {
    local_c50 = local_c58;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_c70 != 0) {
    local_c68 = local_c70;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_c88 != 0) {
    local_c80 = local_c88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ca0 != 0) {
    local_c98 = local_ca0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_cb8 != 0) {
    local_cb0 = local_cb8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_cd0 != 0) {
    local_cc8 = local_cd0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ce1 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_cf8[0])
    ;
  }
  plVar5 = local_d00;
  local_d00 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x68);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb49b18;
  plVar5[0xc] = 0;
  local_dc8 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<>,Read<ActorOwnerComponent,UserEntityIdentifierComponent>,Write<>,AddRemove<SendPacketsComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_dc0,"SendPacketsSystem::sendPacketsSystem",0x24,6);
  local_130 = local_dc8;
  local_dc8 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_dc0,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_d20 != 0) {
    local_d18 = local_d20;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_d38 != 0) {
    local_d30 = local_d38;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_d50 != 0) {
    local_d48 = local_d50;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_d68 != 0) {
    local_d60 = local_d68;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_d80 != 0) {
    local_d78 = local_d80;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_d98 != 0) {
    local_d90 = local_d98;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_da9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_dc0[0])
    ;
  }
  plVar5 = local_dc8;
  local_dc8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x70);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb4ba90;
  local_e90 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,NeedSetPreviousPositionFlagComponent>,Read<>,Write<StateVectorComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_e88,"SetPreviousPositionSystem",0x19,5);
  local_130 = local_e90;
  local_e90 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_e88,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_de8 != 0) {
    local_de0 = local_de8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e00 != 0) {
    local_df8 = local_e00;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e18 != 0) {
    local_e10 = local_e18;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e30 != 0) {
    local_e28 = local_e30;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e48 != 0) {
    local_e40 = local_e48;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e60 != 0) {
    local_e58 = local_e60;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e71 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_e88[0])
    ;
  }
  plVar5 = local_e90;
  local_e90 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x70);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb87688;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,EyeOfEnderFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"EyeOfEnderPreNormalTickSystem",0x1d,1);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x70);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb883e0;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,FallingBlockFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"FallingBlockNormalTickSystem",0x1c,5);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x78);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb421b8;
  plVar5[0xe] = 0;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,MinecartFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<MinecartPreNormalTickBlockPosComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"MinecartPreNormalTickSystem",0x1b,5);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  strictTickingSystemWithInfoFromFunction<&SlimePreNormalTickSystem::_tickSlimePreNormalTickSystem>
            (&local_130,"SlimePreNormalTickSystem",0x18,1);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x70);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb89a20;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,ThrownTridentFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"TridentNormalTick",0x11,3);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118._7_1_ < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x160);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0x29] = 0;
  plVar5[0x28] = 0;
  plVar5[0x2b] = 0;
  plVar5[0x2a] = 0;
  plVar5[0x25] = 0;
  plVar5[0x24] = 0;
  plVar5[0x27] = 0;
  plVar5[0x26] = 0;
  plVar5[0x21] = 0;
  plVar5[0x20] = 0;
  plVar5[0x23] = 0;
  plVar5[0x22] = 0;
  plVar5[0x1d] = 0;
  plVar5[0x1c] = 0;
  plVar5[0x1f] = 0;
  plVar5[0x1e] = 0;
  plVar5[0x19] = 0;
  plVar5[0x18] = 0;
  plVar5[0x1b] = 0;
  plVar5[0x1a] = 0;
  plVar5[0x15] = 0;
  plVar5[0x14] = 0;
  plVar5[0x17] = 0;
  plVar5[0x16] = 0;
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0x13] = 0;
  plVar5[0x12] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10f8fbfc8;
  local_130 = plVar5;
  pcVar10 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x28);
  if ((pcVar10 == (char *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_118 = -0x7fffffffffffffd8;
  local_120 = 0x23;
  builtin_strncpy(pcVar10,"SkipMovementTickSystem::startSystem",0x24);
  local_110 = 5;
  puStack_f8 = (undefined8 *)0x0;
  local_100 = (undefined8 *)0x0;
  local_e8 = 0;
  local_f0 = (undefined8 *)0x0;
  uStack_d8 = 0;
  lStack_e0 = 0;
  local_c8 = 0;
  lStack_d0 = 0;
  puStack_b8 = (undefined8 *)0x0;
  uStack_c0 = 0;
  local_a8 = (undefined8 *)0x0;
  local_b0 = (undefined8 *)0x0;
  lStack_98 = 0;
  local_a0 = 0;
  local_88 = 0;
  uStack_90 = 0;
  uStack_78 = 0;
  local_80 = 0;
  local_108 = 0;
  local_128 = pcVar10;
  puVar12 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar12 == (undefined4 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_f8 = (undefined8 *)(puVar12 + 1);
  *puVar12 = 0x35dd9377;
  lStack_e0 = 0;
  local_e8 = 0;
  lStack_d0 = 0;
  uStack_d8 = 0;
  uStack_c0 = 0;
  local_c8 = 0;
  local_100 = (undefined8 *)puVar12;
  local_f0 = puStack_f8;
  puVar11 = (undefined8 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x14);
  if ((puVar11 == (undefined8 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_1f8 = local_130;
  *(undefined4 *)(puVar11 + 2) = 0x64cab9df;
  puVar11[1] = 0xabd092a191a67f13;
  *puVar11 = 0x94154cce60ca7057;
  local_b0 = (undefined8 *)((long)puVar11 + 0x14);
  lStack_98 = 0;
  local_a0 = 0;
  local_88 = 0;
  uStack_90 = 0;
  uStack_78 = 0;
  local_80 = 0;
  local_70 = StrictTickingSystemTraits<StrictExecutionContext<Filter<PermanentSkipNormalTickComponent>,Read<>,Write<>,AddRemove<SkipNormalTickComponent,ActorMovementTickNeededComponent,InterpolateMovementNeededComponent,ActorMovementSkipped,InterpolationSkipped>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
             ::generateDetailedComponentInfo;
  local_130 = (long *)0x0;
  puStack_b8 = puVar11;
  local_a8 = local_b0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x70);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb8ab40;
  local_f58 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<StateVectorComponent>,Write<RenderPositionComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_f50,"UpdateRenderPosSystem",0x15,9);
  local_130 = local_f58;
  local_f58 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_f50,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_eb0 != 0) {
    local_ea8 = local_eb0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ec8 != 0) {
    local_ec0 = local_ec8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ee0 != 0) {
    local_ed8 = local_ee0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ef8 != 0) {
    local_ef0 = local_ef8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_f10 != 0) {
    local_f08 = local_f10;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_f28 != 0) {
    local_f20 = local_f28;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_f39 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_f50[0])
    ;
  }
  plVar5 = local_f58;
  local_f58 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x60);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb4bb10;
  local_1020 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<>,Write<WalkDistComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_1018,"SetPreviousWalkDistSystem",0x19,5);
  local_130 = local_1020;
  local_1020 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1018,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_f78 != 0) {
    local_f70 = local_f78;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_f90 != 0) {
    local_f88 = local_f90;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_fa8 != 0) {
    local_fa0 = local_fa8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_fc0 != 0) {
    local_fb8 = local_fc0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_fd8 != 0) {
    local_fd0 = local_fd8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_ff0 != 0) {
    local_fe8 = local_ff0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1001 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1018[0]
              );
  }
  plVar5 = local_1020;
  local_1020 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  pcVar10 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x40);
  if ((pcVar10 == (char *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  builtin_strncpy(pcVar10,"SetPreviousPosRotSystem::setPreviousPosRot - ActorBaseTick",0x3b);
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x78);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10f8fc048;
  plVar5[0xe] = 0;
  local_10e8 = plVar5;
  pvVar13 = (void *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x40);
  if ((pvVar13 == (void *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  lStack_10d0 = -0x7fffffffffffffc0;
  local_10d8 = 0x3a;
  local_10e0 = pvVar13;
  _memmove_island(pvVar13,pcVar10,0x3a);
  *(undefined1 *)((long)pvVar13 + 0x3a) = 0;
  local_10c8 = 5;
  uStack_1030 = 0;
  local_1038 = 0;
  lStack_1040 = 0;
  local_1048 = 0;
  lStack_1050 = 0;
  local_1058 = 0;
  puStack_1060 = (undefined4 *)0x0;
  local_1068 = (undefined4 *)0x0;
  puStack_1070 = (undefined4 *)0x0;
  local_1078 = (undefined8 *)0x0;
  puStack_1080 = (undefined8 *)0x0;
  local_1088 = (undefined8 *)0x0;
  uStack_1090 = 0;
  local_1098 = 0;
  lStack_10a0 = 0;
  local_10a8 = (undefined4 *)0x0;
  puStack_10b0 = (undefined4 *)0x0;
  local_10b8 = (undefined4 *)0x0;
  local_10c0 = 0;
  puVar12 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar12 == (undefined4 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_10b0 = puVar12 + 1;
  *puVar12 = 0x91a67f13;
  lStack_10a0 = 0;
  uStack_1090 = 0;
  local_1098 = 0;
  local_10b8 = puVar12;
  local_10a8 = puStack_10b0;
  puVar11 = (undefined8 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,8);
  if ((puVar11 == (undefined8 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_1080 = puVar11 + 1;
  *puVar11 = 0x75df36b71b5d5238;
  local_1088 = puVar11;
  local_1078 = puStack_1080;
  puVar12 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar12 == (undefined4 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_1068 = puVar12 + 1;
  *puVar12 = 0x8cc439dd;
  lStack_1050 = 0;
  local_1058 = 0;
  lStack_1040 = 0;
  local_1048 = 0;
  uStack_1030 = 0;
  local_1038 = 0;
  local_1028 = StrictTickingSystemTraits<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<>,Write<StateVectorComponent,ActorRotationComponent>,AddRemove<PrevPosRotSetThisTickFlagComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
               ::generateDetailedComponentInfo;
  puStack_1070 = puVar12;
  puStack_1060 = local_1068;
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar10);
  local_130 = local_10e8;
  local_10e8 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,&local_10e0,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (lStack_1040 != 0) {
    local_1038 = lStack_1040;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1058 != 0) {
    lStack_1050 = local_1058;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_1070 != (undefined4 *)0x0) {
    local_1068 = puStack_1070;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1088 != (undefined8 *)0x0) {
    puStack_1080 = local_1088;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_10a0 != 0) {
    local_1098 = lStack_10a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_10b8 != (undefined4 *)0x0) {
    puStack_10b0 = local_10b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_10d0 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_10e0);
  }
  plVar5 = local_10e8;
  local_10e8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x68);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10f8fc0c8;
  plVar5[0xc] = 0;
  local_11b0 = plVar5;
  pcVar10 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x30);
  if ((pcVar10 == (char *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_1198 = &DAT_8000000000000030;
  local_11a0 = 0x2e;
  builtin_strncpy(pcVar10,"SetPreviousPosRotSystem::createFlagResetSystem",0x2f);
  local_1190 = 8;
  puStack_1178 = (undefined4 *)0x0;
  local_1180 = (undefined4 *)0x0;
  local_1168 = 0;
  local_1170 = (undefined4 *)0x0;
  uStack_1158 = 0;
  lStack_1160 = 0;
  local_1148 = 0;
  lStack_1150 = 0;
  puStack_1138 = (undefined4 *)0x0;
  uStack_1140 = 0;
  local_1128 = (undefined4 *)0x0;
  local_1130 = (undefined4 *)0x0;
  lStack_1118 = 0;
  local_1120 = 0;
  local_1108 = 0;
  uStack_1110 = 0;
  uStack_10f8 = 0;
  local_1100 = 0;
  local_1188 = 0;
  local_11a8 = pcVar10;
  puVar12 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar12 == (undefined4 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_1178 = puVar12 + 1;
  *puVar12 = 0x91a67f13;
  lStack_1160 = 0;
  local_1168 = 0;
  lStack_1150 = 0;
  uStack_1158 = 0;
  uStack_1140 = 0;
  local_1148 = 0;
  local_1180 = puVar12;
  local_1170 = puStack_1178;
  puVar12 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar12 == (undefined4 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_130 = local_11b0;
  local_1130 = puVar12 + 1;
  *puVar12 = 0x8cc439dd;
  lStack_1118 = 0;
  local_1120 = 0;
  local_1108 = 0;
  uStack_1110 = 0;
  uStack_10f8 = 0;
  local_1100 = 0;
  local_10f0 = StrictTickingSystemTraits<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<>,Write<>,AddRemove<PrevPosRotSetThisTickFlagComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
               ::generateDetailedComponentInfo;
  local_11b0 = (long *)0x0;
  puStack_1138 = puVar12;
  local_1128 = local_1130;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,&local_11a8,0x101);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_1108 != 0) {
    local_1100 = local_1108;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1120 != 0) {
    lStack_1118 = local_1120;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_1138 != (undefined4 *)0x0) {
    local_1130 = puStack_1138;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_1150 != 0) {
    local_1148 = lStack_1150;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1168 != 0) {
    lStack_1160 = local_1168;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1180 != (undefined4 *)0x0) {
    puStack_1178 = local_1180;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if ((long)puStack_1198 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_11a8);
  }
  plVar5 = local_11b0;
  local_11b0 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x40);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fbbf890;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<>,Write<>,AddRemove<UpdateWaterStateRequestComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"UpdateWaterStateRequestSystem",0x1d,5);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_1f8,&local_128,0x101);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  uVar18 = 0;
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    uVar18 = extraout_w1_02;
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    uVar18 = extraout_w1_03;
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
    uVar18 = extraout_w1_04;
  }
  LiquidPhysicsSystem::createFilterSystem
            ((LiquidPhysicsSystem *)(ulong)(byte)pRVar17[1],(bool)uVar18);
  local_2d8 = local_1f8;
  local_1f8 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_2d8,local_1f0);
  if (local_2d8 != (long *)0x0) {
    (**(code **)(*local_2d8 + 8))();
  }
  if (local_150 != 0) {
    local_148 = local_150;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_168 != 0) {
    local_160 = local_168;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_180 != 0) {
    local_178 = local_180;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_198 != 0) {
    local_190 = local_198;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1b0 != 0) {
    local_1a8 = local_1b0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1c8 != 0) {
    local_1c0 = local_1c8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1d9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1f0[0])
    ;
  }
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0xa8);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0x13] = 0;
  plVar5[0x12] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb40268;
  plVar5[0x14] = 0;
  local_2d8 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<>,Read<AABBShapeComponent,SubBBsComponent,ItemActorFlagComponent,DimensionTypeComponent>,Write<StateVectorComponent,UpdateWaterStateRequestComponent>,AddRemove<>,GlobalRead<LocalConstBlockSourceFactoryComponent>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_2d0,"LiquidBlocksFetch",0x11,5);
  local_3a0 = (long **)local_2d8;
  local_2d8 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_3a0,local_2d0);
  if (local_3a0 != (long **)0x0) {
    (**(code **)((long)*local_3a0 + 8))();
  }
  if (local_230 != 0) {
    local_228 = local_230;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_248 != 0) {
    local_240 = local_248;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_260 != 0) {
    local_258 = local_260;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_278 != 0) {
    local_270 = local_278;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_290 != 0) {
    local_288 = local_290;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_2a8 != 0) {
    local_2a0 = local_2a8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_2b9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_2d0[0])
    ;
  }
  plVar5 = local_2d8;
  local_2d8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  pplVar6 = (long **)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x40);
  if ((pplVar6 == (long **)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  pplVar6[5] = (long *)0x0;
  pplVar6[4] = (long *)0x0;
  pplVar6[7] = (long *)0x0;
  pplVar6[6] = (long *)0x0;
  pplVar6[1] = (long *)0x0;
  *pplVar6 = (long *)0x0;
  pplVar6[3] = (long *)0x0;
  pplVar6[2] = (long *)0x0;
  *pplVar6 = (long *)&PTR__StrictTickingSystemFunctionAdapter_10fb3cdd0;
  local_3a0 = pplVar6;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<>,Read<UpdateWaterStateRequestComponent>,Write<>,AddRemove<WasInLavaFlagComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_398,"InLavaSensingSystem",0x13,1);
  local_468 = local_3a0;
  local_3a0 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_468,local_398);
  if (local_468 != (long **)0x0) {
    (*(code *)(*local_468)[1])();
  }
  if (local_2f8 != 0) {
    local_2f0 = local_2f8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_310 != 0) {
    local_308 = local_310;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_328 != 0) {
    local_320 = local_328;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_340 != 0) {
    local_338 = local_340;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_358 != 0) {
    local_350 = local_358;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_370 != 0) {
    local_368 = local_370;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_381 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_398[0])
    ;
  }
  pplVar6 = local_3a0;
  local_3a0 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  strictTickingSystemWithInfoFromFunction<&InWaterSensingSystem::tickInWaterSensing,&InWaterSensingSystem::singleTickInWaterSensing>
            (&local_468,"InWaterSensingSystem",0x14,1);
  local_530 = local_468;
  local_468 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_530,local_460);
  if (local_530 != (long **)0x0) {
    (*(code *)(*local_530)[1])();
  }
  if (local_3c0 != 0) {
    local_3b8 = local_3c0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_3d8 != 0) {
    local_3d0 = local_3d8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_3f0 != 0) {
    local_3e8 = local_3f0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_408 != 0) {
    local_400 = local_408;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_420 != 0) {
    local_418 = local_420;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_438 != 0) {
    local_430 = local_438;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_449 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_460[0])
    ;
  }
  pplVar6 = local_468;
  local_468 = (long **)0x0;
  this = (UnderWaterSensingSystem *)0x0;
  if (pplVar6 != (long **)0x0) {
    this = (UnderWaterSensingSystem *)(**(code **)((long)*pplVar6 + 8))();
  }
  UnderWaterSensingSystem::createSystem(this);
  local_5f8 = local_530;
  local_530 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_5f8,local_528);
  if (local_5f8 != (long **)0x0) {
    (*(code *)(*local_5f8)[1])();
  }
  if (local_488 != 0) {
    local_480 = local_488;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4a0 != 0) {
    local_498 = local_4a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4b8 != 0) {
    local_4b0 = local_4b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4d0 != 0) {
    local_4c8 = local_4d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_4e8 != 0) {
    local_4e0 = local_4e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_500 != 0) {
    local_4f8 = local_500;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_511 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_528[0])
    ;
  }
  pplVar6 = local_530;
  local_530 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  strictTickingSystemWithInfoFromFunction<&SingleViewSystemWithSnapshot<&LiquidSplashRequestSystemImpl::doTick,ViewT<StrictEntityContext,Exclude<PassengerComponent>,UpdateWaterStateRequestComponent_const,Optional<ActorGameTypeComponent_const>,Optional<WasInLavaFlagComponent_const>,Optional<ActorHeadInWaterFlagComponent_const>,Optional<ActorHeadWasInWaterFlagComponent_const>>,EntityModifier<PostSplashGameEventRequestComponent,WaterSplashEffectRequestComponent>>::tick,&SingleViewSystemWithSnapshot<&LiquidSplashRequestSystemImpl::doTick,ViewT<StrictEntityContext,Exclude<PassengerComponent>,UpdateWaterStateRequestComponent_const,Optional<ActorGameTypeComponent_const>,Optional<WasInLavaFlagComponent_const>,Optional<ActorHeadInWaterFlagComponent_const>,Optional<ActorHeadWasInWaterFlagComponent_const>>,EntityModifier<PostSplashGameEventRequestComponent,WaterSplashEffectRequestComponent>>::singleTick>
            (&local_5f8,"LiquidSplashRequestSystem",0x19,7);
  local_6c0 = (long ***)local_5f8;
  local_5f8 = (long **)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_6c0,local_5f0);
  if (local_6c0 != (long ***)0x0) {
    (*(code *)(*local_6c0)[1])();
  }
  if (local_550 != 0) {
    local_548 = local_550;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_568 != 0) {
    local_560 = local_568;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_580 != 0) {
    local_578 = local_580;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_598 != 0) {
    local_590 = local_598;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_5b0 != 0) {
    local_5a8 = local_5b0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_5c8 != 0) {
    local_5c0 = local_5c8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_5d9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_5f0[0])
    ;
  }
  pplVar6 = local_5f8;
  local_5f8 = (long **)0x0;
  if (pplVar6 != (long **)0x0) {
    (**(code **)((long)*pplVar6 + 8))();
  }
  ppplVar7 = (long ***)
             (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                         0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x60);
  if ((ppplVar7 == (long ***)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  ppplVar7[9] = (long **)0x0;
  ppplVar7[8] = (long **)0x0;
  ppplVar7[0xb] = (long **)0x0;
  ppplVar7[10] = (long **)0x0;
  ppplVar7[5] = (long **)0x0;
  ppplVar7[4] = (long **)0x0;
  ppplVar7[7] = (long **)0x0;
  ppplVar7[6] = (long **)0x0;
  ppplVar7[1] = (long **)0x0;
  *ppplVar7 = (long **)0x0;
  ppplVar7[3] = (long **)0x0;
  ppplVar7[2] = (long **)0x0;
  *ppplVar7 = (long **)&PTR__StrictTickingSystemFunctionAdapter_10fb3fab8;
  local_6c0 = ppplVar7;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<>,Read<UpdateWaterStateRequestComponent>,Write<FallDistanceComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_6b8,"LavaResetFallDistanceSystem",0x1b,5);
  local_788 = (long ****)local_6c0;
  local_6c0 = (long ***)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_788,local_6b8,1);
  pppplVar8 = local_788;
  local_788 = (long ****)0x0;
  if (pppplVar8 != (long ****)0x0) {
    (*(code *)(*pppplVar8)[1])();
  }
  if (local_618 != 0) {
    local_610 = local_618;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_630 != 0) {
    local_628 = local_630;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_648 != 0) {
    local_640 = local_648;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_660 != 0) {
    local_658 = local_660;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_678 != 0) {
    local_670 = local_678;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_690 != 0) {
    local_688 = local_690;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_6a1 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_6b8[0])
    ;
  }
  ppplVar7 = local_6c0;
  local_6c0 = (long ***)0x0;
  if (ppplVar7 != (long ***)0x0) {
    (*(code *)(*ppplVar7)[1])();
  }
  pppplVar8 = (long ****)
              (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                          0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker,0xa8);
  if ((pppplVar8 == (long ****)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  pppplVar8[0x11] = (long ***)0x0;
  pppplVar8[0x10] = (long ***)0x0;
  pppplVar8[0x13] = (long ***)0x0;
  pppplVar8[0x12] = (long ***)0x0;
  pppplVar8[0xd] = (long ***)0x0;
  pppplVar8[0xc] = (long ***)0x0;
  pppplVar8[0xf] = (long ***)0x0;
  pppplVar8[0xe] = (long ***)0x0;
  pppplVar8[9] = (long ***)0x0;
  pppplVar8[8] = (long ***)0x0;
  pppplVar8[0xb] = (long ***)0x0;
  pppplVar8[10] = (long ***)0x0;
  pppplVar8[5] = (long ***)0x0;
  pppplVar8[4] = (long ***)0x0;
  pppplVar8[7] = (long ***)0x0;
  pppplVar8[6] = (long ***)0x0;
  pppplVar8[1] = (long ***)0x0;
  *pppplVar8 = (long ***)0x0;
  pppplVar8[3] = (long ***)0x0;
  pppplVar8[2] = (long ***)0x0;
  *pppplVar8 = (long ***)&PTR__StrictTickingSystemFunctionAdapter_10fb40438;
  pppplVar8[0x14] = (long ***)0x0;
  local_788 = pppplVar8;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<PostSplashGameEventRequestComponent>,Read<WaterSplashEffectRequestComponent>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_780,"LiquidSplashSystem",0x12,7);
  local_850 = (long *****)local_788;
  local_788 = (long ****)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_850,local_780);
  if (local_850 != (long *****)0x0) {
    (*(code *)(*local_850)[1])();
  }
  if (local_6e0 != 0) {
    local_6d8 = local_6e0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_6f8 != 0) {
    local_6f0 = local_6f8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_710 != 0) {
    local_708 = local_710;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_728 != 0) {
    local_720 = local_728;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_740 != 0) {
    local_738 = local_740;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_758 != 0) {
    local_750 = local_758;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_769 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_780[0])
    ;
  }
  pppplVar8 = local_788;
  local_788 = (long ****)0x0;
  if (pppplVar8 != (long ****)0x0) {
    (*(code *)(*pppplVar8)[1])();
  }
  if (((byte)pRVar17[1] & 1) == 0) {
    ppppplVar9 = (long *****)
                 (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker
                             + 0x10))
                           (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                            8);
    if ((ppppplVar9 == (long *****)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    *ppppplVar9 = (long ****)&PTR__SystemImpl_10fb4ad18;
    local_850 = ppppplVar9;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<UpdateWaterStateRequestComponent>,Read<ActorOwnerComponent>,Write<>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (&local_848,"ServerStandInCauldronSystem",0x1b,5);
    local_918 = (long ******)local_850;
    local_850 = (long *****)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
              (pEVar4,&local_918,&local_848);
    if (local_918 != (long ******)0x0) {
      (*(code *)(*local_918)[1])();
    }
    if (lStack_7a8 != 0) {
      local_7a0 = lStack_7a8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_7c0 != 0) {
      lStack_7b8 = local_7c0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_7d8 != (undefined8 *)0x0) {
      local_7d0 = puStack_7d8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_7f0 != 0) {
      lStack_7e8 = local_7f0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_808 != 0) {
      local_800 = lStack_808;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_820 != 0) {
      lStack_818 = local_820;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_838 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_848);
    }
    ppppplVar9 = local_850;
    local_850 = (long *****)0x0;
    if (ppppplVar9 != (long *****)0x0) {
      (*(code *)(*ppppplVar9)[1])();
    }
  }
  if (((DAT_110067508 & 1) == 0) &&
     (iVar3 = ___cxa_guard_acquire_island(&DAT_110067508), iVar3 != 0)) {
    entt::type_info::
    type_info<RemoveFromAllEntitiesSystem<UpdateWaterStateRequestComponent,PostSplashGameEventRequestComponent,WaterSplashEffectRequestComponent>>
              ();
    ___cxa_guard_release_island(&DAT_110067508);
  }
  uVar1 = DAT_1100677a0;
  pvVar13 = DAT_110067798;
  if (0x7ffffffffffffff7 < DAT_1100677a0) {
    std::string::__throw_length_error_abi_ne200100_();
    return;
  }
  if (DAT_1100677a0 < 0x17) {
    local_200 = CONCAT17((char)DAT_1100677a0,(undefined7)local_200);
    ppppppplVar14 = (long *******)&local_210;
    if (DAT_1100677a0 != 0) goto LAB_101608070;
  }
  else {
    uVar2 = 0x19;
    if ((DAT_1100677a0 | 7) != 0x17) {
      uVar2 = (DAT_1100677a0 | 7) + 1;
    }
    ppppppplVar14 =
         (long *******)
         (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x10)
         )(&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,uVar2);
    if ((ppppppplVar14 == (long *******)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    local_200 = uVar2 | 0x8000000000000000;
    local_208 = uVar1;
    local_210 = ppppppplVar14;
LAB_101608070:
    _memmove_island(ppppppplVar14,pvVar13,uVar1);
  }
  *(undefined1 *)((long)ppppppplVar14 + uVar1) = 0;
  uVar1 = local_208;
  ppppppplVar14 = local_210;
  if (-1 < (long)local_200) {
    uVar1 = local_200 >> 0x38;
    ppppppplVar14 = (long *******)&local_210;
  }
  pppppplVar15 = (long ******)
                 (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker
                             + 0x10))
                           (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                            0x20);
  if ((pppppplVar15 == (long ******)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  pppppplVar15[1] = (long *****)0x0;
  *pppppplVar15 = (long *****)0x0;
  pppppplVar15[3] = (long *****)0x0;
  pppppplVar15[2] = (long *****)0x0;
  *pppppplVar15 = (long *****)&PTR__StrictTickingSystemFunctionAdapter_10f8fbf48;
  local_918 = pppppplVar15;
  if (0x7ffffffffffffff7 < uVar1) {
    std::string::__throw_length_error_abi_ne200100_();
    return;
  }
  if (uVar1 < 0x17) {
    local_900 = CONCAT17((char)uVar1,(undefined7)local_900);
    pppppppuVar16 = &local_910;
    if (uVar1 == 0) goto LAB_1016081c0;
  }
  else {
    uVar2 = 0x19;
    if ((uVar1 | 7) != 0x17) {
      uVar2 = (uVar1 | 7) + 1;
    }
    pppppppuVar16 =
         (undefined8 *******)
         (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x10)
         )(&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,uVar2);
    if ((pppppppuVar16 == (undefined8 *******)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    local_900 = uVar2 | 0x8000000000000000;
    local_910 = pppppppuVar16;
    local_908 = uVar1;
  }
  _memmove_island(pppppppuVar16,ppppppplVar14,uVar1);
LAB_1016081c0:
  *(undefined1 *)((long)pppppppuVar16 + uVar1) = 0;
  local_8f8 = 8;
  local_8f0 = 0;
  lStack_8e0 = 0;
  local_8e8 = 0;
  lStack_8d0 = 0;
  local_8d8 = 0;
  uStack_8c0 = 0;
  local_8c8 = 0;
  lStack_8b0 = 0;
  local_8b8 = 0;
  puStack_8a0 = (undefined8 *)0x0;
  local_8a8 = 0;
  puStack_890 = (undefined8 *)0x0;
  local_898 = (undefined8 *)0x0;
  lStack_880 = 0;
  local_888 = 0;
  lStack_870 = 0;
  local_878 = 0;
  uStack_860 = 0;
  local_868 = 0;
  puVar11 = (undefined8 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0xc);
  if ((puVar11 == (undefined8 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  *puVar11 = 0x453fba3e4238f6e8;
  *(undefined4 *)(puVar11 + 1) = 0x4a592ed2;
  local_898 = (undefined8 *)((long)puVar11 + 0xc);
  lStack_880 = 0;
  local_888 = 0;
  lStack_870 = 0;
  local_878 = 0;
  uStack_860 = 0;
  local_868 = 0;
  local_858 = StrictTickingSystemTraits<StrictExecutionContext<Filter<>,Read<>,Write<>,AddRemove<UpdateWaterStateRequestComponent,PostSplashGameEventRequestComponent,WaterSplashEffectRequestComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
              ::generateDetailedComponentInfo;
  puStack_8a0 = puVar11;
  puStack_890 = local_898;
  if ((long)local_200 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_210);
  }
  local_210 = (long *******)local_918;
  local_918 = (long ******)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory,VanillaSystemCategories::UpdateWaterState>
            (pEVar4,&local_210,&local_910);
  if (local_210 != (long *******)0x0) {
    (*(code *)(*local_210)[1])();
  }
  if (lStack_870 != 0) {
    local_868 = lStack_870;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_888 != 0) {
    lStack_880 = local_888;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_8a0 != (undefined8 *)0x0) {
    local_898 = puStack_8a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_8b8 != 0) {
    lStack_8b0 = local_8b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_8d0 != 0) {
    local_8c8 = lStack_8d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_8e8 != 0) {
    lStack_8e0 = local_8e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if ((long)local_900 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_910);
  }
  pppppplVar15 = local_918;
  local_918 = (long ******)0x0;
  if (pppppplVar15 != (long ******)0x0) {
    (*(code *)(*pppppplVar15)[1])();
  }
  SolidMobSystem::registerSystems(pEVar4,(bool)pRVar17[1]);
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x90);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb42f88;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,MobFlagComponent>,Read<>,Write<ActorHeadRotationComponent,ActorRotationComponent,MobBodyRotationComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"MobSetPreviousRotSystem",0x17,5);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (((byte)pRVar17[1] & 1) == 0) {
    strictTickingSystemWithInfoFromFunction<&SingleViewSystemWithBlockSource<&MinecartCanSnapOnRailSystem::_checkCanSnapOnRail,ViewT<StrictEntityContext,Include<InterpolateMovementNeededComponent,RailMovementComponent>,StateVectorComponent_const>,EntityModifier<SnapOnRailComponent>>::tick>
              (&local_130,"MinecartCanSnapOnRailSystem",0x1b,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    strictTickingSystemWithInfoFromFunction<&SingleViewSystemWithBlockSource<&MinecartMoveAlongRailSystem::_preRailMovementCalculateMinecartPositionSystem,ViewT<StrictEntityContext,Include<RailMovementComponent>,OffsetsComponent_const,StateVectorComponent_const,FallDistanceComponent,SnapOnRailComponent>,EntityModifier<ActorSetPositionRequestComponent>>::tick>
              (&local_130,"MinecartMoveAlongRailSystem::preRailMovementPositionSystem",0x3a,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    uVar18 = 0;
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
      uVar18 = extraout_w1_05;
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
      uVar18 = extraout_w1_06;
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
      uVar18 = extraout_w1_07;
    }
    ActorSetPosSystem::createSystem((ActorSetPosSystem *)(ulong)(byte)pRVar17[1],(bool)uVar18);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    strictTickingSystemWithInfoFromFunction<&MinecartMoveAlongRailSystem::_tickCalculateRailMovementSystem>
              (&local_130,"MinecartMoveAlongRailSystem::railMovementSystem",0x2f,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    strictTickingSystemWithInfoFromFunction<&MinecartComeOffRailSystem::_tickMinecartComeOffRailSystem>
              (&local_130,"MinecartComeOffRailSystem",0x19,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    registerActorMoveSystems(pEVar4,pRVar17);
    RemoveFromAllEntitiesSystem<MoveRequestComponent>::createRemoveFromAllEntitiesSystem(&local_130)
    ;
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    strictTickingSystemWithInfoFromFunction<&SingleViewSystemWithBlockSource<&MinecartMoveAlongRailSystem::_postRailMovementCalculateMinecartPositionSystem,ViewT<StrictEntityContext,Include<RailMovementComponent>,SnapOnRailComponent_const,StateVectorComponent>,EntityModifier<ActorSetPositionRequestComponent>>::tick>
              (&local_1f8,"MinecartMoveAlongRailSystem::postRailMovementPositionSystem",0x3b,5);
    local_2d8 = local_1f8;
    local_1f8 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_2d8,local_1f0,1);
    plVar5 = local_2d8;
    local_2d8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_150 != 0) {
      local_148 = local_150;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_168 != 0) {
      local_160 = local_168;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_180 != 0) {
      local_178 = local_180;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_198 != 0) {
      local_190 = local_198;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1b0 != 0) {
      local_1a8 = local_1b0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    uVar18 = 0;
    if (local_1c8 != 0) {
      local_1c0 = local_1c8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
      uVar18 = extraout_w1_08;
    }
    if (local_1d9 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_1f0[0]);
      uVar18 = extraout_w1_09;
    }
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
      uVar18 = extraout_w1_10;
    }
    ActorSetPosSystem::createSystem((ActorSetPosSystem *)(ulong)(byte)pRVar17[1],(bool)uVar18);
    local_2d8 = local_1f8;
    local_1f8 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_2d8,local_1f0,1);
    plVar5 = local_2d8;
    local_2d8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_150 != 0) {
      local_148 = local_150;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_168 != 0) {
      local_160 = local_168;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_180 != 0) {
      local_178 = local_180;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_198 != 0) {
      local_190 = local_198;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1b0 != 0) {
      local_1a8 = local_1b0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1c8 != 0) {
      local_1c0 = local_1c8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1d9 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_1f0[0]);
    }
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    RemoveFromAllEntitiesSystem<SnapOnRailComponent>::createRemoveFromAllEntitiesSystem
              (&local_1f8,"MinecartMoveAlongRailSystem::cleanupSystem",0x2a,8);
    local_2d8 = local_1f8;
    local_1f8 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_2d8,local_1f0,1);
    plVar5 = local_2d8;
    local_2d8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_150 != 0) {
      local_148 = local_150;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_168 != 0) {
      local_160 = local_168;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_180 != 0) {
      local_178 = local_180;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_198 != 0) {
      local_190 = local_198;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1b0 != 0) {
      local_1a8 = local_1b0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1c8 != 0) {
      local_1c0 = local_1c8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1d9 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_1f0[0]);
    }
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  strictTickingSystemWithInfoFromFunction<&CollidableMobNotifierSystem::tickSystem>
            (&local_1278,"CollidableMobNotifierSystem",0x1b,5);
  local_130 = local_1278;
  local_1278 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1270,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_11d0 != 0) {
    local_11c8 = local_11d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_11e8 != 0) {
    local_11e0 = local_11e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1200 != 0) {
    local_11f8 = local_1200;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1218 != 0) {
    local_1210 = local_1218;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1230 != 0) {
    local_1228 = local_1230;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  uVar18 = 0;
  if (local_1248 != 0) {
    local_1240 = local_1248;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    uVar18 = extraout_w1_11;
  }
  if (local_1259 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1270[0]
              );
    uVar18 = extraout_w1_12;
  }
  plVar5 = local_1278;
  local_1278 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
    uVar18 = extraout_w1_13;
  }
  if (pRVar17[1] == (RegistrationOptions)0x1) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x70);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb452a0;
    local_1340 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<MovementInterpolatorComponent>,Write<ReplayStateComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_1338,"MovementInterpolatorSystem::copyInterpolateComponent",0x34,5);
    local_130 = local_1340;
    local_1340 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_1338,1);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_1298 != 0) {
      local_1290 = local_1298;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_12b0 != 0) {
      local_12a8 = local_12b0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_12c8 != 0) {
      local_12c0 = local_12c8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_12e0 != 0) {
      local_12d8 = local_12e0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_12f8 != 0) {
      local_12f0 = local_12f8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    uVar18 = 0;
    if (local_1310 != 0) {
      local_1308 = local_1310;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
      uVar18 = extraout_w1_14;
    }
    if (local_1321 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_1338[0]);
      uVar18 = extraout_w1_15;
    }
    plVar5 = local_1340;
    local_1340 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
      uVar18 = extraout_w1_16;
    }
  }
  MovementInterpolatorSystem::createTickSystem
            ((MovementInterpolatorSystem *)(ulong)(byte)pRVar17[1],(bool)uVar18);
  local_130 = local_1408;
  local_1408 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1400,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_1360 != 0) {
    local_1358 = local_1360;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1378 != 0) {
    local_1370 = local_1378;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1390 != 0) {
    local_1388 = local_1390;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_13a8 != 0) {
    local_13a0 = local_13a8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_13c0 != 0) {
    local_13b8 = local_13c0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  uVar18 = 0;
  if (local_13d8 != 0) {
    local_13d0 = local_13d8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    uVar18 = extraout_w1_17;
  }
  if (local_13e9 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1400[0]
              );
    uVar18 = extraout_w1_18;
  }
  plVar5 = local_1408;
  local_1408 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
    uVar18 = extraout_w1_19;
  }
  if (pRVar17[1] == (RegistrationOptions)0x1) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x68);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb451a0;
    plVar5[0xc] = 0;
    local_14d0 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<>,Read<>,Write<MovementInterpolatorComponent>,AddRemove<QueuedMovementInterpolationComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_14c8,"MovementInterpolatorSystem::handleQueuedMovementInterpolation",0x3d,5);
    local_130 = local_14d0;
    local_14d0 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_14c8,1);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_1428 != 0) {
      local_1420 = local_1428;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1440 != 0) {
      local_1438 = local_1440;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1458 != 0) {
      local_1450 = local_1458;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1470 != 0) {
      local_1468 = local_1470;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1488 != 0) {
      local_1480 = local_1488;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    uVar18 = 0;
    if (local_14a0 != 0) {
      local_1498 = local_14a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
      uVar18 = extraout_w1_20;
    }
    if (local_14b1 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_14c8[0]);
      uVar18 = extraout_w1_21;
    }
    plVar5 = local_14d0;
    local_14d0 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
      uVar18 = extraout_w1_22;
    }
  }
  ActorSetPosSystem::createSystem((ActorSetPosSystem *)(ulong)(byte)pRVar17[1],(bool)uVar18);
  local_130 = local_1598;
  local_1598 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1590,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_14f0 != 0) {
    local_14e8 = local_14f0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1508 != 0) {
    local_1500 = local_1508;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1520 != 0) {
    local_1518 = local_1520;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1538 != 0) {
    local_1530 = local_1538;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1550 != 0) {
    local_1548 = local_1550;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1568 != 0) {
    local_1560 = local_1568;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1579 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1590[0]
              );
  }
  plVar5 = local_1598;
  local_1598 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x80);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb45220;
  local_1660 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<MinecartFlagComponent,InterpolateMovementNeededComponent,OnGroundFlagComponent>,Read<MovementInterpolatorComponent>,Write<StateVectorComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_1658,"MovementInterpolatorSystem::onGroundPostTick",0x2c,5);
  local_130 = local_1660;
  local_1660 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1658,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_15b8 != 0) {
    local_15b0 = local_15b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_15d0 != 0) {
    local_15c8 = local_15d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_15e8 != 0) {
    local_15e0 = local_15e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1600 != 0) {
    local_15f8 = local_1600;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1618 != 0) {
    local_1610 = local_1618;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1630 != 0) {
    local_1628 = local_1630;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1641 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1658[0]
              );
  }
  plVar5 = local_1660;
  local_1660 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (((byte)pRVar17[1] & 1) == 0) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x70);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb4c598;
    local_130 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,MobFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (&local_128,"SoulSpeedAttributeSystem",0x18,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x60);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb456c0;
  local_130 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorTickNeededComponent>,Read<>,Write<OfferFlowerTickComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (&local_128,"OfferFlowerTickSystem",0x15,1);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  this_00 = (LadderResetFallDamageSystem *)0x0;
  if (plVar5 != (long *)0x0) {
    this_00 = (LadderResetFallDamageSystem *)(**(code **)(*plVar5 + 8))();
  }
  LadderResetFallDamageSystem::createLadderResetFallDamageSystem(this_00);
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  FireworksMovementSystems::registerRocketMovementSystems(pEVar4,(bool)pRVar17[1]);
  registerActorAiStepSystems(pEVar4,pRVar17);
  HasAutoSteppedFilterSystem::registerSystems(pEVar4);
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x160);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0x29] = 0;
  plVar5[0x28] = 0;
  plVar5[0x2b] = 0;
  plVar5[0x2a] = 0;
  plVar5[0x25] = 0;
  plVar5[0x24] = 0;
  plVar5[0x27] = 0;
  plVar5[0x26] = 0;
  plVar5[0x21] = 0;
  plVar5[0x20] = 0;
  plVar5[0x23] = 0;
  plVar5[0x22] = 0;
  plVar5[0x1d] = 0;
  plVar5[0x1c] = 0;
  plVar5[0x1f] = 0;
  plVar5[0x1e] = 0;
  plVar5[0x19] = 0;
  plVar5[0x18] = 0;
  plVar5[0x1b] = 0;
  plVar5[0x1a] = 0;
  plVar5[0x15] = 0;
  plVar5[0x14] = 0;
  plVar5[0x17] = 0;
  plVar5[0x16] = 0;
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0x13] = 0;
  plVar5[0x12] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb3c440;
  local_1728 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent,MobFlagComponent>,Read<StateVectorComponent,DynamicRenderOffsetComponent,MobBodyRotationComponent,MobHurtTimeComponent,ActorDataFlagComponent,BlazeFlagComponent,LavaSlimeFlagComponent,OnFireComponent,PassengerComponent,MobIsJumpingFlagComponent>,Write<ActorWalkAnimationComponent,MobAnimationComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_1720,"HardcodedAnimationSystem",0x18,0);
  local_130 = local_1728;
  local_1728 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1720,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_1680 != 0) {
    local_1678 = local_1680;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1698 != 0) {
    local_1690 = local_1698;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_16b0 != 0) {
    local_16a8 = local_16b0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_16c8 != 0) {
    local_16c0 = local_16c8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_16e0 != 0) {
    local_16d8 = local_16e0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_16f8 != 0) {
    local_16f0 = local_16f8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1709 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1720[0]
              );
  }
  plVar5 = local_1728;
  local_1728 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (((byte)pRVar17[1] & 1) == 0) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x70);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb88a30;
    local_17f0 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,MobFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_17e8,"FrostWalkSystem",0xf,5);
    local_130 = local_17f0;
    local_17f0 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_17e8,0x101);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_1748 != 0) {
      local_1740 = local_1748;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1760 != 0) {
      local_1758 = local_1760;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1778 != 0) {
      local_1770 = local_1778;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1790 != 0) {
      local_1788 = local_1790;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_17a8 != 0) {
      local_17a0 = local_17a8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_17c0 != 0) {
      local_17b8 = local_17c0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_17d1 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_17e8[0]);
    }
    plVar5 = local_17f0;
    local_17f0 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,200);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0x15] = 0;
  plVar5[0x14] = 0;
  plVar5[0x17] = 0;
  plVar5[0x16] = 0;
  plVar5[0x11] = 0;
  plVar5[0x10] = 0;
  plVar5[0x13] = 0;
  plVar5[0x12] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[0xf] = 0;
  plVar5[0xe] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10f8fc148;
  plVar5[0x18] = 0;
  local_130 = plVar5;
  pcVar10 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x28);
  if ((pcVar10 == (char *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_118 = -0x7fffffffffffffd8;
  local_120 = 0x21;
  builtin_strncpy(pcVar10,"SkipMovementTickSystem::endSystem",0x22);
  local_110 = 5;
  puStack_f8 = (undefined8 *)0x0;
  local_100 = (undefined8 *)0x0;
  local_e8 = 0;
  local_f0 = (undefined8 *)0x0;
  uStack_d8 = 0;
  lStack_e0 = 0;
  local_c8 = 0;
  lStack_d0 = 0;
  puStack_b8 = (undefined8 *)0x0;
  uStack_c0 = 0;
  local_a8 = (undefined8 *)0x0;
  local_b0 = (undefined8 *)0x0;
  lStack_98 = 0;
  local_a0 = 0;
  local_88 = 0;
  uStack_90 = 0;
  uStack_78 = 0;
  local_80 = 0;
  local_108 = 0;
  local_128 = pcVar10;
  puVar12 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar12 == (undefined4 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_f8 = (undefined8 *)(puVar12 + 1);
  *puVar12 = 0x60ca7057;
  lStack_e0 = 0;
  local_e8 = 0;
  lStack_d0 = 0;
  uStack_d8 = 0;
  uStack_c0 = 0;
  local_c8 = 0;
  local_100 = (undefined8 *)puVar12;
  local_f0 = puStack_f8;
  puVar11 = (undefined8 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x10);
  if ((puVar11 == (undefined8 *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_1f8 = local_130;
  local_b0 = puVar11 + 2;
  puVar11[1] = 0x64cab9dfabd092a1;
  *puVar11 = 0x91a67f1394154cce;
  lStack_98 = 0;
  local_a0 = 0;
  local_88 = 0;
  uStack_90 = 0;
  uStack_78 = 0;
  local_80 = 0;
  local_70 = StrictTickingSystemTraits<StrictExecutionContext<Filter<SkipNormalTickComponent>,Read<>,Write<>,AddRemove<ActorMovementTickNeededComponent,InterpolateMovementNeededComponent,ActorMovementSkipped,InterpolationSkipped>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
             ::generateDetailedComponentInfo;
  local_130 = (long *)0x0;
  puStack_b8 = puVar11;
  local_a8 = local_b0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (pRVar17[1] == (RegistrationOptions)0x1) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x240);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    _bzero_island(plVar5,0x240);
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb7ef98;
    local_130 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorRemovedFlagComponent,InterpolateMovementNeededComponent,BeeFlagComponent,BatFlagComponent,ExperienceOrbFlagComponent,FireworksRocketFlagComponent,FishingHookFlagComponent,HorseFlagComponent,ItemActorFlagComponent,MinecartFlagComponent,PandaFlagComponent,PrimedTntFlagComponent,SlimeFlagComponent,WolfFlagComponent,ShulkerFlagComponent,SlimeWasOnGroundPreNormalTickComponent>,Read<MinecartPreNormalTickBlockPosComponent>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (&local_128,"ActorPostNormalTick",0x13,1);
  }
  else {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x240);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    _bzero_island(plVar5,0x240);
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb7f018;
    local_130 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorRemovedFlagComponent,InterpolateMovementNeededComponent,BeeFlagComponent,BatFlagComponent,ExperienceOrbFlagComponent,FireworksRocketFlagComponent,FishingHookFlagComponent,HorseFlagComponent,ItemActorFlagComponent,MinecartFlagComponent,PandaFlagComponent,PrimedTntFlagComponent,SlimeFlagComponent,WolfFlagComponent,ShulkerFlagComponent,SlimeWasOnGroundPreNormalTickComponent>,Read<MinecartPreNormalTickBlockPosComponent>,Write<ActorOwnerComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (&local_128,"ActorPostNormalTick",0x13,1);
  }
  local_1f8 = local_130;
  local_130 = (long *)0x0;
  IEntitySystemsCollection::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
  plVar5 = local_1f8;
  local_1f8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_88 != 0) {
    local_80 = local_88;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_a0 != 0) {
    lStack_98 = local_a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (puStack_b8 != (undefined8 *)0x0) {
    local_b0 = puStack_b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (lStack_d0 != 0) {
    local_c8 = lStack_d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_e8 != 0) {
    lStack_e0 = local_e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_100 != (undefined8 *)0x0) {
    puStack_f8 = local_100;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (uStack_118 < 0) {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
  }
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x70);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[0xd] = 0;
  plVar5[0xc] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb8a870;
  local_18b8 = plVar5;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorRemovedFlagComponent,InterpolateMovementNeededComponent>,Read<>,Write<FishAnimationComponent,StateVectorComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_18b0,"UpdateFishAnimationAmountSystem",0x1f,0);
  local_130 = local_18b8;
  local_18b8 = (long *)0x0;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_18b0,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_1810 != 0) {
    local_1808 = local_1810;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1828 != 0) {
    local_1820 = local_1828;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1840 != 0) {
    local_1838 = local_1840;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1858 != 0) {
    local_1850 = local_1858;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1870 != 0) {
    local_1868 = local_1870;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1888 != 0) {
    local_1880 = local_1888;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1899 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_18b0[0]
              );
  }
  plVar5 = local_18b8;
  local_18b8 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (pRVar17[1] == (RegistrationOptions)0x1) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0xc0);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0x15] = 0;
    plVar5[0x14] = 0;
    plVar5[0x17] = 0;
    plVar5[0x16] = 0;
    plVar5[0x11] = 0;
    plVar5[0x10] = 0;
    plVar5[0x13] = 0;
    plVar5[0x12] = 0;
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[0xf] = 0;
    plVar5[0xe] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb82098;
    local_1980 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,PlayerComponent>,Read<StateVectorComponent,ActorUniqueIDComponent,EventingDispatcherComponent>,Write<BounceComponent,EventingRequestQueueComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (local_1978,"BounceEventingSystem",0x14,5);
    local_130 = local_1980;
    local_1980 = (long *)0x0;
    IEntitySystems::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory>
              (pEVar4,&local_130,local_1978,1);
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_18d8 != 0) {
      local_18d0 = local_18d8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_18f0 != 0) {
      local_18e8 = local_18f0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1908 != 0) {
      local_1900 = local_1908;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1920 != 0) {
      local_1918 = local_1920;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1938 != 0) {
      local_1930 = local_1938;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1950 != 0) {
      local_1948 = local_1950;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_1961 < '\0') {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                 local_1978[0]);
    }
    plVar5 = local_1980;
    local_1980 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x60);
  if ((plVar5 == (long *)0x0) &&
     (iVar3 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar3 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  plVar5[9] = 0;
  plVar5[8] = 0;
  plVar5[0xb] = 0;
  plVar5[10] = 0;
  plVar5[5] = 0;
  plVar5[4] = 0;
  plVar5[7] = 0;
  plVar5[6] = 0;
  plVar5[1] = 0;
  *plVar5 = 0;
  plVar5[3] = 0;
  plVar5[2] = 0;
  *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb494c8;
  systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<InterpolateMovementNeededComponent>,Read<>,Write<PlayerPositionModeComponent>,AddRemove<>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
            (local_1a40,"ResetPositionModeSystem",0x17,5);
  local_130 = plVar5;
  IEntitySystems::
  registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections,EntitySystems::EditorSystemCategory>
            (pEVar4,&local_130,local_1a40,1);
  plVar5 = local_130;
  local_130 = (long *)0x0;
  if (plVar5 != (long *)0x0) {
    (**(code **)(*plVar5 + 8))();
  }
  if (local_19a0 != 0) {
    local_1998 = local_19a0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_19b8 != 0) {
    local_19b0 = local_19b8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_19d0 != 0) {
    local_19c8 = local_19d0;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_19e8 != 0) {
    local_19e0 = local_19e8;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1a00 != 0) {
    local_19f8 = local_1a00;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1a18 != 0) {
    local_1a10 = local_1a18;
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
  }
  if (local_1a29 < '\0') {
    (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_1a40[0]
              );
  }
  if (((byte)pRVar17[1] & 1) == 0) {
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x68);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10f8fc1c8;
    plVar5[0xc] = 0;
    local_130 = plVar5;
    pcVar10 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                   mAllocatorAndTracker + 0x10))
                                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker,0x48);
    if ((pcVar10 == (char *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    uStack_118 = -0x7fffffffffffffb8;
    local_120 = 0x44;
    builtin_strncpy(pcVar10,"AddToAllEntitiesInViewSystem::ServerPlayerPushActorsRequestComponent",
                    0x45);
    local_110 = 5;
    puStack_f8 = (undefined8 *)0x0;
    local_100 = (undefined8 *)0x0;
    local_e8 = 0;
    local_f0 = (undefined8 *)0x0;
    uStack_d8 = 0;
    lStack_e0 = 0;
    local_c8 = 0;
    lStack_d0 = 0;
    puStack_b8 = (undefined8 *)0x0;
    uStack_c0 = 0;
    local_a8 = (undefined8 *)0x0;
    local_b0 = (undefined8 *)0x0;
    lStack_98 = 0;
    local_a0 = 0;
    local_88 = 0;
    uStack_90 = 0;
    uStack_78 = 0;
    local_80 = 0;
    local_108 = 0;
    local_128 = pcVar10;
    puVar11 = (undefined8 *)
              (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                          0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker,8);
    if ((puVar11 == (undefined8 *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    puStack_f8 = puVar11 + 1;
    *puVar11 = 0x94154cce122c9226;
    lStack_e0 = 0;
    local_e8 = 0;
    lStack_d0 = 0;
    uStack_d8 = 0;
    uStack_c0 = 0;
    local_c8 = 0;
    local_100 = puVar11;
    local_f0 = puStack_f8;
    puVar12 = (undefined4 *)
              (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                          0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker,4);
    if ((puVar12 == (undefined4 *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    local_1f8 = local_130;
    local_b0 = (undefined8 *)(puVar12 + 1);
    *puVar12 = 0x124f2e4b;
    lStack_98 = 0;
    local_a0 = 0;
    local_88 = 0;
    uStack_90 = 0;
    uStack_78 = 0;
    local_80 = 0;
    local_70 = StrictTickingSystemTraits<StrictExecutionContext<Filter<ServerPlayerComponent,ActorMovementTickNeededComponent>,Read<>,Write<>,AddRemove<PushActorsRequestComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>
               ::generateDetailedComponentInfo;
    local_130 = (long *)0x0;
    puStack_b8 = (undefined8 *)puVar12;
    local_a8 = local_b0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    plVar5 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                  mAllocatorAndTracker + 0x10))
                               (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,0x88);
    if ((plVar5 == (long *)0x0) &&
       (iVar3 = Bedrock::Diagnostics::handleAssert
                          ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                           "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                           ,"void *operator new(size_t)"), iVar3 != 0)) {
      ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
    }
    plVar5[0xd] = 0;
    plVar5[0xc] = 0;
    plVar5[0xf] = 0;
    plVar5[0xe] = 0;
    plVar5[9] = 0;
    plVar5[8] = 0;
    plVar5[0xb] = 0;
    plVar5[10] = 0;
    plVar5[5] = 0;
    plVar5[4] = 0;
    plVar5[7] = 0;
    plVar5[6] = 0;
    plVar5[1] = 0;
    *plVar5 = 0;
    plVar5[3] = 0;
    plVar5[2] = 0;
    *plVar5 = (long)&PTR__StrictTickingSystemFunctionAdapter_10fb47a40;
    plVar5[0x10] = 0;
    local_130 = plVar5;
    systemInfoFromTraits<IStrictTickingSystem<StrictExecutionContext<Filter<ActorMovementTickNeededComponent,MobFlagComponent>,Read<>,Write<ActorOwnerComponent>,AddRemove<PushActorsRequestComponent>,GlobalRead<>,GlobalWrite<>,EntityFactoryT<>>>>
              (&local_128,"PushActorsSystem",0x10,5);
    local_1f8 = local_130;
    local_130 = (long *)0x0;
    IEntitySystemsCollection::
    registerTickingSystem<EntitySystems::GameSystemCategory,EntitySystems::EditorSystemCategory,EntitySystems::UsedInServerPlayerMovement,EntitySystems::UsedInClientMovementCorrections>
              (*(undefined8 *)(pEVar4 + 0x28),&local_1f8,&local_128,1);
    plVar5 = local_1f8;
    local_1f8 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
    if (local_88 != 0) {
      local_80 = local_88;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_a0 != 0) {
      lStack_98 = local_a0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (puStack_b8 != (undefined8 *)0x0) {
      local_b0 = puStack_b8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (lStack_d0 != 0) {
      local_c8 = lStack_d0;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_e8 != 0) {
      lStack_e0 = local_e8;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (local_100 != (undefined8 *)0x0) {
      puStack_f8 = local_100;
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker);
    }
    if (uStack_118 < 0) {
      (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
                (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,local_128);
    }
    plVar5 = local_130;
    local_130 = (long *)0x0;
    if (plVar5 != (long *)0x0) {
      (**(code **)(*plVar5 + 8))();
    }
  }
  return;
}

