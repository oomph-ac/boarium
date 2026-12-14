
/* FeatureToggles::_registerFeatures() */

void FeatureToggles::_registerFeatures(void)

{
  undefined4 *puVar1;
  undefined6 uVar2;
  undefined1 uVar3;
  undefined1 uVar4;
  int iVar5;
  FeatureToggles *pFVar6;
  char *pcVar7;
  char *pcVar8;
  undefined **ppuVar9;
  undefined4 *puVar10;
  long *plVar11;
  undefined **ppuVar12;
  long lVar13;
  char *local_f90;
  char acStack_f88 [8];
  undefined8 uStack_f80;
  char *local_f78;
  undefined8 local_f70;
  undefined1 *puStack_f68;
  undefined **local_f60;
  FeatureToggles *pFStack_f58;
  undefined ***local_f48;
  long alStack_f40 [3];
  long *local_f28;
  undefined **local_f20;
  FeatureToggles *pFStack_f18;
  undefined ***local_f08;
  long alStack_f00 [3];
  long *local_ee8;
  undefined **local_ee0;
  FeatureToggles *pFStack_ed8;
  undefined ***local_ec8;
  long alStack_ec0 [3];
  long *local_ea8;
  undefined **local_ea0;
  FeatureToggles *pFStack_e98;
  undefined ***local_e88;
  undefined **local_e80;
  FeatureToggles *local_e78;
  ulong uStack_e70;
  undefined ***local_e68;
  long alStack_e60 [3];
  long *local_e48;
  long alStack_e40 [3];
  long *local_e28;
  undefined8 local_e20;
  undefined6 uStack_e18;
  undefined1 uStack_e12;
  undefined1 uStack_e11;
  undefined8 uStack_e10;
  long *local_e08;
  undefined **local_e00;
  FeatureToggles *local_df8;
  undefined4 *puStack_df0;
  undefined ***local_de8;
  undefined **local_de0;
  FeatureToggles *local_dd8;
  undefined8 uStack_dd0;
  undefined ***local_dc8;
  undefined **local_dc0;
  undefined6 uStack_db8;
  undefined2 uStack_db2;
  undefined2 uStack_db0;
  undefined2 uStack_dae;
  undefined1 uStack_dac;
  undefined1 uStack_dab;
  undefined1 uStack_daa;
  undefined1 uStack_da9;
  undefined ***local_da8;
  undefined **local_da0;
  FeatureToggles *local_d98;
  undefined ***local_d88;
  long alStack_d80 [3];
  long *local_d68;
  undefined **local_d60;
  FeatureToggles *local_d58;
  undefined ***local_d48;
  long alStack_d40 [3];
  long *local_d28;
  undefined **local_d20;
  FeatureToggles *local_d18;
  undefined ***local_d08;
  long alStack_d00 [3];
  long *local_ce8;
  undefined **local_ce0;
  FeatureToggles *local_cd8;
  undefined ***local_cc8;
  long alStack_cc0 [3];
  long *local_ca8;
  long alStack_ca0 [3];
  long *local_c88;
  long alStack_c80 [3];
  long *local_c68;
  long alStack_c60 [3];
  long *local_c48;
  long alStack_c40 [3];
  long *local_c28;
  long alStack_c20 [3];
  long *local_c08;
  long alStack_c00 [3];
  long *local_be8;
  long local_be0 [3];
  long *local_bc8;
  long alStack_bc0 [3];
  long *local_ba8;
  long local_ba0 [3];
  long *local_b88;
  long alStack_b80 [3];
  long *local_b68;
  undefined **local_b60;
  FeatureToggles *local_b58;
  undefined ***local_b48;
  long alStack_b40 [3];
  long *local_b28;
  undefined8 local_b20;
  undefined5 uStack_b18;
  undefined1 uStack_b13;
  undefined1 uStack_b12;
  undefined1 uStack_b11;
  undefined1 uStack_b10;
  undefined1 uStack_b0f;
  undefined1 uStack_b0e;
  undefined1 uStack_b0d;
  undefined1 uStack_b0c;
  undefined1 uStack_b0b;
  undefined1 uStack_b0a;
  undefined1 uStack_b09;
  long *local_b08;
  long alStack_af8 [3];
  long *local_ae0;
  long alStack_ad8 [3];
  long *local_ac0;
  long alStack_ab8 [3];
  long *local_aa0;
  long alStack_a98 [3];
  long *local_a80;
  long alStack_a78 [3];
  long *local_a60;
  long alStack_a58 [3];
  long *local_a40;
  long alStack_a38 [3];
  long *local_a20;
  long alStack_a18 [3];
  long *local_a00;
  long alStack_9f8 [3];
  long *local_9e0;
  long alStack_9d8 [3];
  long *local_9c0;
  long alStack_9b8 [3];
  long *local_9a0;
  long alStack_998 [3];
  long *local_980;
  long alStack_978 [3];
  long *local_960;
  long alStack_958 [3];
  long *local_940;
  undefined **local_938;
  FeatureToggles *local_930;
  undefined8 local_928;
  undefined ***local_920;
  undefined **local_918;
  FeatureToggles *local_910;
  undefined8 local_908;
  undefined ***local_900;
  long alStack_8f8 [3];
  long *local_8e0;
  long alStack_8d8 [3];
  long *local_8c0;
  long alStack_8b8 [3];
  long *local_8a0;
  long alStack_898 [3];
  long *local_880;
  long alStack_878 [3];
  long *local_860;
  long alStack_858 [3];
  long *local_840;
  long alStack_838 [3];
  long *local_820;
  long alStack_818 [3];
  long *local_800;
  long alStack_7f8 [3];
  long *local_7e0;
  long alStack_7d8 [3];
  long *local_7c0;
  long alStack_7b8 [3];
  long *local_7a0;
  long alStack_798 [3];
  long *local_780;
  long alStack_778 [3];
  long *local_760;
  long alStack_758 [3];
  long *local_740;
  long alStack_738 [3];
  long *local_720;
  long alStack_718 [3];
  long *local_700;
  long alStack_6f8 [3];
  long *local_6e0;
  long alStack_6d8 [3];
  long *local_6c0;
  long alStack_6b8 [3];
  long *local_6a0;
  long alStack_698 [3];
  long *local_680;
  long alStack_678 [3];
  long *local_660;
  long alStack_658 [3];
  long *local_640;
  long alStack_638 [3];
  long *local_620;
  long alStack_618 [3];
  long *local_600;
  long alStack_5f8 [3];
  long *local_5e0;
  long alStack_5d8 [3];
  long *local_5c0;
  long alStack_5b8 [3];
  long *local_5a0;
  long alStack_598 [3];
  long *local_580;
  long alStack_578 [3];
  long *local_560;
  long alStack_558 [3];
  long *local_540;
  long alStack_538 [3];
  long *local_520;
  long alStack_518 [3];
  long *local_500;
  long alStack_4f8 [3];
  long *local_4e0;
  long alStack_4d8 [3];
  long *local_4c0;
  long alStack_4b8 [3];
  long *local_4a0;
  long alStack_498 [3];
  long *local_480;
  long alStack_478 [3];
  long *local_460;
  long alStack_458 [3];
  long *local_440;
  long alStack_438 [3];
  long *local_420;
  long alStack_418 [3];
  long *local_400;
  long alStack_3f8 [3];
  long *local_3e0;
  long alStack_3d8 [3];
  long *local_3c0;
  long alStack_3b8 [3];
  long *local_3a0;
  long alStack_398 [3];
  long *local_380;
  long alStack_378 [3];
  long *local_360;
  long alStack_358 [3];
  long *local_340;
  long alStack_338 [3];
  long *local_320;
  long alStack_318 [3];
  long *local_300;
  long alStack_2f8 [3];
  long *local_2e0;
  long alStack_2d8 [3];
  long *local_2c0;
  long alStack_2b8 [3];
  long *local_2a0;
  long alStack_298 [3];
  long *local_280;
  long alStack_278 [3];
  long *local_260;
  long alStack_258 [3];
  long *local_240;
  long alStack_238 [3];
  long *local_220;
  long alStack_218 [3];
  long *local_200;
  long alStack_1f8 [3];
  long *local_1e0;
  long alStack_1d8 [3];
  long *local_1c0;
  long alStack_1b8 [3];
  long *local_1a0;
  long alStack_198 [3];
  long *local_180;
  long alStack_178 [3];
  long *local_160;
  long alStack_158 [3];
  long *local_140;
  long alStack_138 [3];
  long *local_120;
  long alStack_118 [3];
  long *local_100;
  long alStack_f8 [3];
  long *local_e0;
  long alStack_d8 [3];
  long *local_c0;
  long alStack_b8 [3];
  long *local_a0;
  long alStack_98 [3];
  long *local_80;
  long local_78;
  
  pFVar6 = (FeatureToggles *)(*(code *)PTR____chkstk_darwin_10f7e80f0)();
  local_78 = *(long *)PTR____stack_chk_guard_10f7e80f8;
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000019;
  uStack_e18 = 0x17;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Packet Profiling",0x18);
  uStack_b09 = 0x15;
  uStack_b18 = 0x74656b6361;
  local_b20._0_5_ = 0x6c62616e65;
  local_b20._5_3_ = 0x705f65;
  uStack_b13 = 0x5f;
  uStack_b12 = 0x70;
  uStack_b11 = 0x72;
  uStack_b10 = 0x6f;
  uStack_b0f = 0x66;
  uStack_b0e = 0x69;
  uStack_b0d = 0x6c;
  uStack_b0c = 0x65;
  uStack_b0b = 0;
  local_80 = (long *)0x0;
  local_a0 = (long *)0x0;
  _registerFeature(pFVar6,0,1,&local_e20,&local_b20,0,0,alStack_98,alStack_b8);
  if (local_a0 == alStack_b8) {
    lVar13 = 0x20;
LAB_105e84938:
    (**(code **)(*local_a0 + lVar13))();
  }
  else if (local_a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84938;
  }
  if (local_80 == alStack_98) {
    lVar13 = 0x20;
LAB_105e84964:
    (**(code **)(*local_80 + lVar13))();
  }
  else if (local_80 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84964;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  uStack_e10 = (undefined4 *)CONCAT17(0xe,(undefined7)uStack_e10);
  local_e20._0_6_ = 0x736d6c616552;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x45;
  uStack_e18 = 0x64656c62616e;
  uStack_e12 = 0;
  uStack_b09 = 0xd;
  local_b20._0_5_ = 0x6c62616e65;
  local_b20._5_3_ = 0x725f65;
  uStack_b18 = 0x736d6c6165;
  uStack_b13 = 0;
  local_c0 = (long *)0x0;
  local_e0 = (long *)0x0;
  _registerFeature(pFVar6,3,8,&local_e20,&local_b20,1,0,alStack_d8,alStack_f8);
  if (local_e0 == alStack_f8) {
    lVar13 = 0x20;
LAB_105e84a1c:
    (**(code **)(*local_e0 + lVar13))();
  }
  else if (local_e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84a1c;
  }
  if (local_c0 == alStack_d8) {
    lVar13 = 0x20;
LAB_105e84a48:
    (**(code **)(*local_c0 + lVar13))();
  }
  else if (local_c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84a48;
  }
  uStack_e10 = (undefined4 *)CONCAT17(0xe,(undefined7)uStack_e10);
  local_e20._0_6_ = 0x736d6c616552;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x43;
  uStack_e18 = 0x746e65746e6f;
  uStack_e12 = 0;
  uStack_b09 = 0x15;
  uStack_b18 = 0x736d6c6165;
  local_b20._0_5_ = 0x656b636170;
  local_b20._5_3_ = 0x725f74;
  uStack_b13 = 0x5f;
  uStack_b12 = 99;
  uStack_b11 = 0x6f;
  uStack_b10 = 0x6e;
  uStack_b0f = 0x74;
  uStack_b0e = 0x65;
  uStack_b0d = 0x6e;
  uStack_b0c = 0x74;
  uStack_b0b = 0;
  local_100 = (long *)0x0;
  local_120 = (long *)0x0;
  _registerFeature(pFVar6,3,10,&local_e20,&local_b20,1,0,alStack_118,alStack_138);
  if (local_120 == alStack_138) {
    lVar13 = 0x20;
LAB_105e84aec:
    (**(code **)(*local_120 + lVar13))();
  }
  else if (local_120 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84aec;
  }
  if (local_100 == alStack_118) {
    lVar13 = 0x20;
LAB_105e84b18:
    (**(code **)(*local_100 + lVar13))();
  }
  else if (local_100 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84b18;
  }
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x25;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Send Invalid Realms Purchase Receipts",0x26);
  uStack_b09 = 0x12;
  uStack_b10 = 0x70;
  uStack_b0f = 0x74;
  uStack_b18 = 0x65725f6461;
  uStack_b13 = 99;
  uStack_b12 = 0x65;
  uStack_b11 = 0x69;
  local_b20._0_5_ = 0x6d6c616572;
  local_b20._5_3_ = 0x625f73;
  uStack_b0e = 0;
  local_140 = (long *)0x0;
  local_160 = (long *)0x0;
  _registerFeature(pFVar6,3,9,&local_e20,&local_b20,0,0,alStack_158,alStack_178);
  if (local_160 == alStack_178) {
    lVar13 = 0x20;
LAB_105e84c18:
    (**(code **)(*local_160 + lVar13))();
  }
  else if (local_160 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84c18;
  }
  if (local_140 == alStack_158) {
    lVar13 = 0x20;
LAB_105e84c44:
    (**(code **)(*local_140 + lVar13))();
  }
  else if (local_140 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84c44;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1d;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Allow Stories in split screen",0x1e);
  uStack_b09 = 0x13;
  uStack_b10 = 0x65;
  uStack_b0f = 0x65;
  uStack_b0e = 0x6e;
  uStack_b18 = 0x5f74696c70;
  uStack_b13 = 0x73;
  uStack_b12 = 99;
  uStack_b11 = 0x72;
  local_b20._0_5_ = 0x6d6c616572;
  local_b20._5_3_ = 0x735f73;
  uStack_b0d = 0;
  local_180 = (long *)0x0;
  local_1a0 = (long *)0x0;
  _registerFeature(pFVar6,3,0xb,&local_e20,&local_b20,0,0,alStack_198,alStack_1b8);
  if (local_1a0 == alStack_1b8) {
    lVar13 = 0x20;
LAB_105e84d60:
    (**(code **)(*local_1a0 + lVar13))();
  }
  else if (local_1a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84d60;
  }
  if (local_180 == alStack_198) {
    lVar13 = 0x20;
LAB_105e84d8c:
    (**(code **)(*local_180 + lVar13))();
  }
  else if (local_180 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84d8c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1f;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable new Ore UI purchase flow",0x20);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1e;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"realms_ore_ui_purchase_enabled",0x1f);
  local_1c0 = (long *)0x0;
  local_1e0 = (long *)0x0;
  _registerFeature(pFVar6,3,0xc,&local_e20,&local_b20,0,0,alStack_1d8,alStack_1f8);
  if (local_1e0 == alStack_1f8) {
    lVar13 = 0x20;
LAB_105e84f04:
    (**(code **)(*local_1e0 + lVar13))();
  }
  else if (local_1e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84f04;
  }
  if (local_1c0 == alStack_1d8) {
    lVar13 = 0x20;
LAB_105e84f30:
    (**(code **)(*local_1c0 + lVar13))();
  }
  else if (local_1c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e84f30;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)&DAT_8000000000000030;
  uStack_e18 = 0x28;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Switch purchasing multiple Realms",0x29);
  uStack_b09 = 0x14;
  uStack_b10 = 0x61;
  uStack_b0f = 0x6c;
  uStack_b0e = 0x6d;
  uStack_b0d = 0x73;
  uStack_b18 = 0x6374697753;
  uStack_b13 = 0x68;
  uStack_b12 = 0x52;
  uStack_b11 = 0x65;
  local_b20._0_5_ = 0x69746c754d;
  local_b20._5_3_ = 0x656c70;
  uStack_b0c = 0;
  local_200 = (long *)0x0;
  local_220 = (long *)0x0;
  _registerFeature(pFVar6,3,0xd,&local_e20,&local_b20,0,0,alStack_218,alStack_238);
  if (local_220 == alStack_238) {
    lVar13 = 0x20;
LAB_105e85060:
    (**(code **)(*local_220 + lVar13))();
  }
  else if (local_220 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85060;
  }
  if (local_200 == alStack_218) {
    lVar13 = 0x20;
LAB_105e8508c:
    (**(code **)(*local_200 + lVar13))();
  }
  else if (local_200 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8508c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x19;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Switch Test Offers",0x1a);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x19;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"realms_switch_test_offers",0x1a);
  local_240 = (long *)0x0;
  local_260 = (long *)0x0;
  _registerFeature(pFVar6,3,0x14,&local_e20,&local_b20,0,0,alStack_258,alStack_278);
  if (local_260 == alStack_278) {
    lVar13 = 0x20;
LAB_105e851fc:
    (**(code **)(*local_260 + lVar13))();
  }
  else if (local_260 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e851fc;
  }
  if (local_240 == alStack_258) {
    lVar13 = 0x20;
LAB_105e85228:
    (**(code **)(*local_240 + lVar13))();
  }
  else if (local_240 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85228;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)&DAT_8000000000000030;
  uStack_e18 = 0x29;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Show debug drawer button in the Game Menu",0x2a);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x22;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"show_game_menu_debug_drawer_button",0x23);
  local_280 = (long *)0x0;
  local_2a0 = (long *)0x0;
  _registerFeature(pFVar6,1,5,&local_e20,&local_b20,0,0,alStack_298,alStack_2b8);
  if (local_2a0 == alStack_2b8) {
    lVar13 = 0x20;
LAB_105e853b4:
    (**(code **)(*local_2a0 + lVar13))();
  }
  else if (local_2a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e853b4;
  }
  if (local_280 == alStack_298) {
    lVar13 = 0x20;
LAB_105e853e0:
    (**(code **)(*local_280 + lVar13))();
  }
  else if (local_280 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e853e0;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)&DAT_8000000000000030;
  uStack_e18 = 0x2b;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"JSON UI Async Loading and Screen Animations",0x2c);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x26;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"ui_async_loading_and_screen_animations",0x27);
  local_2c0 = (long *)0x0;
  local_2e0 = (long *)0x0;
  _registerFeature(pFVar6,1,2,&local_e20,&local_b20,1,0,alStack_2d8,alStack_2f8);
  if (local_2e0 == alStack_2f8) {
    lVar13 = 0x20;
LAB_105e85568:
    (**(code **)(*local_2e0 + lVar13))();
  }
  else if (local_2e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85568;
  }
  if (local_2c0 == alStack_2d8) {
    lVar13 = 0x20;
LAB_105e85594:
    (**(code **)(*local_2c0 + lVar13))();
  }
  else if (local_2c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85594;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x22;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Allow 3rd Party Server Splitscreen",0x23);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x22;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"allow_3rd_party_server_splitscreen",0x23);
  local_300 = (long *)0x0;
  local_320 = (long *)0x0;
  _registerFeature(pFVar6,0,3,&local_e20,&local_b20,0,0,alStack_318,alStack_338);
  if (local_320 == alStack_338) {
    lVar13 = 0x20;
LAB_105e85710:
    (**(code **)(*local_320 + lVar13))();
  }
  else if (local_320 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85710;
  }
  if (local_300 == alStack_318) {
    lVar13 = 0x20;
LAB_105e8573c:
    (**(code **)(*local_300 + lVar13))();
  }
  else if (local_300 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8573c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x33;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Expose all hidden commands (requires level restart)",0x34);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1a;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"dev_expose_hidden_commands",0x1b);
  local_340 = (long *)0x0;
  local_360 = (long *)0x0;
  _registerFeature(pFVar6,0,4,&local_e20,&local_b20,0,0,alStack_358,alStack_378);
  if (local_360 == alStack_378) {
    lVar13 = 0x20;
LAB_105e858d4:
    (**(code **)(*local_360 + lVar13))();
  }
  else if (local_360 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e858d4;
  }
  if (local_340 == alStack_358) {
    lVar13 = 0x20;
LAB_105e85900:
    (**(code **)(*local_340 + lVar13))();
  }
  else if (local_340 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85900;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x58);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000058;
  uStack_e18 = 0x51;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,
                  "Load true type fonts specified in font_metadata.json when booting the application"
                  ,0x52);
  uStack_b09 = 0x15;
  uStack_b18 = 0x6174616461;
  local_b20._0_5_ = 0x5f746e6f66;
  local_b20._5_3_ = 0x74656d;
  uStack_b13 = 0x5f;
  uStack_b12 = 0x6c;
  uStack_b11 = 0x6f;
  uStack_b10 = 0x61;
  uStack_b0f = 100;
  uStack_b0e = 0x69;
  uStack_b0d = 0x6e;
  uStack_b0c = 0x67;
  uStack_b0b = 0;
  local_380 = (long *)0x0;
  local_3a0 = (long *)0x0;
  _registerFeature(pFVar6,1,0x22,&local_e20,&local_b20,1,0,alStack_398,alStack_3b8);
  if (local_3a0 == alStack_3b8) {
    lVar13 = 0x20;
LAB_105e85a34:
    (**(code **)(*local_3a0 + lVar13))();
  }
  else if (local_3a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85a34;
  }
  if (local_380 == alStack_398) {
    lVar13 = 0x20;
LAB_105e85a60:
    (**(code **)(*local_380 + lVar13))();
  }
  else if (local_380 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85a60;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x22;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Report Raycasting Capable Hardware",0x23);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x22;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"report_raycasting_capable_hardware",0x23);
  local_3c0 = (long *)0x0;
  local_3e0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x2a,&local_e20,&local_b20,0,0,alStack_3d8,alStack_3f8);
  if (local_3e0 == alStack_3f8) {
    lVar13 = 0x20;
LAB_105e85bc8:
    (**(code **)(*local_3e0 + lVar13))();
  }
  else if (local_3e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85bc8;
  }
  if (local_3c0 == alStack_3d8) {
    lVar13 = 0x20;
LAB_105e85bf4:
    (**(code **)(*local_3c0 + lVar13))();
  }
  else if (local_3c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85bf4;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1d;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Local Profanity Filter",0x1e);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x19;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x17;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_profanity_filter",0x18);
  local_400 = (long *)0x0;
  local_420 = (long *)0x0;
  _registerFeature(pFVar6,0,0x31,&local_e20,&local_b20,1,0,alStack_418,alStack_438);
  if (local_420 == alStack_438) {
    lVar13 = 0x20;
LAB_105e85d70:
    (**(code **)(*local_420 + lVar13))();
  }
  else if (local_420 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85d70;
  }
  if (local_400 == alStack_418) {
    lVar13 = 0x20;
LAB_105e85d9c:
    (**(code **)(*local_400 + lVar13))();
  }
  else if (local_400 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85d9c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1e;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Remote Profanity Filter",0x1f);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1e;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_remote_profanity_filter",0x1f);
  local_440 = (long *)0x0;
  local_460 = (long *)0x0;
  _registerFeature(pFVar6,0,0x32,&local_e20,&local_b20,1,0,alStack_458,alStack_478);
  if (local_460 == alStack_478) {
    lVar13 = 0x20;
LAB_105e85f18:
    (**(code **)(*local_460 + lVar13))();
  }
  else if (local_460 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85f18;
  }
  if (local_440 == alStack_458) {
    lVar13 = 0x20;
LAB_105e85f44:
    (**(code **)(*local_440 + lVar13))();
  }
  else if (local_440 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e85f44;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x18;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Experimental Render Path",0x19);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1b;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"dev_experimental_renderpath",0x1c);
  local_480 = (long *)0x0;
  local_4a0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x1d,&local_e20,&local_b20,1,0,alStack_498,alStack_4b8);
  if (local_4a0 == alStack_4b8) {
    lVar13 = 0x20;
LAB_105e860cc:
    (**(code **)(*local_4a0 + lVar13))();
  }
  else if (local_4a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e860cc;
  }
  if (local_480 == alStack_498) {
    lVar13 = 0x20;
LAB_105e860f8:
    (**(code **)(*local_480 + lVar13))();
  }
  else if (local_480 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e860f8;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)&DAT_8000000000000030;
  uStack_e18 = 0x2c;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable LevelStorage (Requires level restart)",0x2d);
  uStack_b09 = 0xd;
  local_b20._0_5_ = 0x6c6576656c;
  local_b20._5_3_ = 0x74735f;
  uStack_b18 = 0x656761726f;
  uStack_b13 = 0;
  local_4c0 = (long *)0x0;
  local_4e0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x1f,&local_e20,&local_b20,1,0,alStack_4d8,alStack_4f8);
  if (local_4e0 == alStack_4f8) {
    lVar13 = 0x20;
LAB_105e86220:
    (**(code **)(*local_4e0 + lVar13))();
  }
  else if (local_4e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86220;
  }
  if (local_4c0 == alStack_4d8) {
    lVar13 = 0x20;
LAB_105e8624c:
    (**(code **)(*local_4c0 + lVar13))();
  }
  else if (local_4c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8624c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x21;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable DBStorage performance data",0x22);
  uStack_b09 = 0x14;
  uStack_b10 = 100;
  uStack_b0f = 0x61;
  uStack_b0e = 0x74;
  uStack_b0d = 0x61;
  uStack_b18 = 0x65705f6567;
  uStack_b13 = 0x72;
  uStack_b12 = 0x66;
  uStack_b11 = 0x5f;
  local_b20._0_5_ = 0x74735f6264;
  local_b20._5_3_ = 0x61726f;
  uStack_b0c = 0;
  local_500 = (long *)0x0;
  local_520 = (long *)0x0;
  _registerFeature(pFVar6,0,0x21,&local_e20,&local_b20,0,0,alStack_518,alStack_538);
  if (local_520 == alStack_538) {
    lVar13 = 0x20;
LAB_105e86364:
    (**(code **)(*local_520 + lVar13))();
  }
  else if (local_520 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86364;
  }
  if (local_500 == alStack_518) {
    lVar13 = 0x20;
LAB_105e86390:
    (**(code **)(*local_500 + lVar13))();
  }
  else if (local_500 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86390;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x24;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"External World Template Pack Sources",0x25);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x24;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"external_world_template_pack_sources",0x25);
  local_540 = (long *)0x0;
  local_560 = (long *)0x0;
  _registerFeature(pFVar6,0,0xf,&local_e20,&local_b20,1,0,alStack_558,alStack_578);
  if (local_560 == alStack_578) {
    lVar13 = 0x20;
LAB_105e86508:
    (**(code **)(*local_560 + lVar13))();
  }
  else if (local_560 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86508;
  }
  if (local_540 == alStack_558) {
    lVar13 = 0x20;
LAB_105e86534:
    (**(code **)(*local_540 + lVar13))();
  }
  else if (local_540 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86534;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  uStack_e10 = (undefined4 *)CONCAT17(0x12,(undefined7)uStack_e10);
  uStack_e18 = 0x69542064616f;
  uStack_e12 = 0x6d;
  uStack_e11 = 0x65;
  local_e20._0_6_ = 0x656c62616e45;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x4c;
  uStack_e10 = (undefined4 *)CONCAT53(uStack_e10._3_5_,0x7372);
  uStack_b09 = 0x12;
  uStack_b10 = 0x72;
  uStack_b0f = 0x73;
  uStack_b18 = 0x745f64616f;
  uStack_b13 = 0x69;
  uStack_b12 = 0x6d;
  uStack_b11 = 0x65;
  local_b20._0_5_ = 0x6c62616e65;
  local_b20._5_3_ = 0x6c5f65;
  uStack_b0e = 0;
  local_580 = (long *)0x0;
  local_5a0 = (long *)0x0;
  _registerFeature(pFVar6,0,0xe,&local_e20,&local_b20,0,0,alStack_598,alStack_5b8);
  if (local_5a0 == alStack_5b8) {
    lVar13 = 0x20;
LAB_105e865f8:
    (**(code **)(*local_5a0 + lVar13))();
  }
  else if (local_5a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e865f8;
  }
  if (local_580 == alStack_598) {
    lVar13 = 0x20;
LAB_105e86624:
    (**(code **)(*local_580 + lVar13))();
  }
  else if (local_580 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86624;
  }
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x33;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Allow Virtual Keyboard and Mouse (requires restart)",0x34);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1a;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"virtual_keyboard_and_mouse",0x1b);
  local_5c0 = (long *)0x0;
  local_5e0 = (long *)0x0;
  _registerFeature(pFVar6,0,7,&local_e20,&local_b20,0,0,alStack_5d8,alStack_5f8);
  if (local_5e0 == alStack_5f8) {
    lVar13 = 0x20;
LAB_105e86784:
    (**(code **)(*local_5e0 + lVar13))();
  }
  else if (local_5e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86784;
  }
  if (local_5c0 == alStack_5d8) {
    lVar13 = 0x20;
LAB_105e867b0:
    (**(code **)(*local_5c0 + lVar13))();
  }
  else if (local_5c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e867b0;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)&DAT_8000000000000030;
  uStack_e18 = 0x2a;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Ore UI Debugging (requires restart)",0x2b);
  uStack_b09 = 0x10;
  uStack_b18 = 0x6767756265;
  uStack_b13 = 0x69;
  uStack_b12 = 0x6e;
  uStack_b11 = 0x67;
  local_b20._0_5_ = 0x755f65726f;
  local_b20._5_3_ = 0x645f69;
  uStack_b10 = 0;
  local_600 = (long *)0x0;
  local_620 = (long *)0x0;
  _registerFeature(pFVar6,1,6,&local_e20,&local_b20,0,0,alStack_618,alStack_638);
  if (local_620 == alStack_638) {
    lVar13 = 0x20;
LAB_105e868d0:
    (**(code **)(*local_620 + lVar13))();
  }
  else if (local_620 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e868d0;
  }
  if (local_600 == alStack_618) {
    lVar13 = 0x20;
LAB_105e868fc:
    (**(code **)(*local_600 + lVar13))();
  }
  else if (local_600 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e868fc;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  uStack_e10 = (undefined4 *)CONCAT17(0x11,(undefined7)uStack_e10);
  uStack_e18 = 0x66664f207665;
  uStack_e12 = 0x65;
  uStack_e11 = 0x72;
  local_e20._0_6_ = 0x656c62616e45;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x44;
  uStack_e10 = (undefined4 *)CONCAT62(uStack_e10._2_6_,0x73);
  uStack_b09 = 0x11;
  uStack_b18 = 0x666f5f7665;
  uStack_b13 = 0x66;
  uStack_b12 = 0x65;
  uStack_b11 = 0x72;
  local_b20._0_5_ = 0x6c62616e65;
  local_b20._5_3_ = 0x645f65;
  uStack_b10 = 0x73;
  uStack_b0f = 0;
  local_640 = (long *)0x0;
  local_660 = (long *)0x0;
  _registerFeature(pFVar6,2,0x1c,&local_e20,&local_b20,1,0,alStack_658,alStack_678);
  if (local_660 == alStack_678) {
    lVar13 = 0x20;
LAB_105e869a4:
    (**(code **)(*local_660 + lVar13))();
  }
  else if (local_660 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e869a4;
  }
  if (local_640 == alStack_658) {
    lVar13 = 0x20;
LAB_105e869d0:
    (**(code **)(*local_640 + lVar13))();
  }
  else if (local_640 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e869d0;
  }
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1f;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Code Builder Notebook UX",0x20);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1e;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_codebuilder_notenook_ux",0x1f);
  local_680 = (long *)0x0;
  local_6a0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x1e,&local_e20,&local_b20,0,0,alStack_698,alStack_6b8);
  if (local_6a0 == alStack_6b8) {
    lVar13 = 0x20;
LAB_105e86b24:
    (**(code **)(*local_6a0 + lVar13))();
  }
  else if (local_6a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86b24;
  }
  if (local_680 == alStack_698) {
    lVar13 = 0x20;
LAB_105e86b50:
    (**(code **)(*local_680 + lVar13))();
  }
  else if (local_680 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86b50;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x34;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Use Discovery Staging Environment (requires restart)",0x35);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x19;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"use_discovery_staging_env",0x1a);
  local_6c0 = (long *)0x0;
  local_6e0 = (long *)0x0;
  _registerFeature(pFVar6,4,0x10,&local_e20,&local_b20,1,0,alStack_6d8,alStack_6f8);
  if (local_6e0 == alStack_6f8) {
    lVar13 = 0x20;
LAB_105e86ce0:
    (**(code **)(*local_6e0 + lVar13))();
  }
  else if (local_6e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86ce0;
  }
  if (local_6c0 == alStack_6d8) {
    lVar13 = 0x20;
LAB_105e86d0c:
    (**(code **)(*local_6c0 + lVar13))();
  }
  else if (local_6c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86d0c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x30;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Use Discovery Dev Environment (requires restart)",0x31);
  uStack_b09 = 0x15;
  uStack_b18 = 0x797265766f;
  local_b20._0_5_ = 0x645f657375;
  local_b20._5_3_ = 0x637369;
  uStack_b13 = 0x5f;
  uStack_b12 = 100;
  uStack_b11 = 0x65;
  uStack_b10 = 0x76;
  uStack_b0f = 0x5f;
  uStack_b0e = 0x65;
  uStack_b0d = 0x6e;
  uStack_b0c = 0x76;
  uStack_b0b = 0;
  local_700 = (long *)0x0;
  local_720 = (long *)0x0;
  _registerFeature(pFVar6,4,0x11,&local_e20,&local_b20,0,0,alStack_718,alStack_738);
  if (local_720 == alStack_738) {
    lVar13 = 0x20;
LAB_105e86e34:
    (**(code **)(*local_720 + lVar13))();
  }
  else if (local_720 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86e34;
  }
  if (local_700 == alStack_718) {
    lVar13 = 0x20;
LAB_105e86e60:
    (**(code **)(*local_700 + lVar13))();
  }
  else if (local_700 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86e60;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x32;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Use Discovery Local Environment (requires restart)",0x33);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x19;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x17;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"use_discovery_local_env",0x18);
  local_740 = (long *)0x0;
  local_760 = (long *)0x0;
  _registerFeature(pFVar6,4,0x12,&local_e20,&local_b20,0,0,alStack_758,alStack_778);
  if (local_760 == alStack_778) {
    lVar13 = 0x20;
LAB_105e86fd8:
    (**(code **)(*local_760 + lVar13))();
  }
  else if (local_760 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e86fd8;
  }
  if (local_740 == alStack_758) {
    lVar13 = 0x20;
LAB_105e87004:
    (**(code **)(*local_740 + lVar13))();
  }
  else if (local_740 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87004;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x31;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Use Discovery Perf Environment (requires restart)",0x32);
  uStack_b18 = 0x797265766f;
  uStack_b13 = 0x5f;
  local_b20._0_5_ = 0x645f657375;
  local_b20._5_3_ = 0x637369;
  uStack_b12 = 0x70;
  uStack_b11 = 0x65;
  uStack_b10 = 0x72;
  uStack_b0f = 0x66;
  uStack_b0e = 0x5f;
  uStack_b0d = 0x65;
  uStack_b0c = 0x6e;
  uStack_b0b = 0x76;
  uStack_b0a = 0;
  uStack_b09 = 0x16;
  local_780 = (long *)0x0;
  local_7a0 = (long *)0x0;
  _registerFeature(pFVar6,4,0x13,&local_e20,&local_b20,0,0,alStack_798,alStack_7b8);
  if (local_7a0 == alStack_7b8) {
    lVar13 = 0x20;
LAB_105e8712c:
    (**(code **)(*local_7a0 + lVar13))();
  }
  else if (local_7a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8712c;
  }
  if (local_780 == alStack_798) {
    lVar13 = 0x20;
LAB_105e87158:
    (**(code **)(*local_780 + lVar13))();
  }
  else if (local_780 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87158;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  uStack_e10 = (undefined4 *)CONCAT17(0xe,(undefined7)uStack_e10);
  local_e20._0_6_ = 0x656c62616e45;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x50;
  uStack_e18 = 0x616e6f737265;
  uStack_e12 = 0;
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar7,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar7 >> 0x28);
  uStack_b10 = 0x19;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x17;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar7,"persona_feature_enabled",0x18);
  local_7c0 = (long *)0x0;
  local_7e0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x17,&local_e20,&local_b20,0,0,alStack_7d8,alStack_7f8);
  if (local_7e0 == alStack_7f8) {
    lVar13 = 0x20;
LAB_105e87268:
    (**(code **)(*local_7e0 + lVar13))();
  }
  else if (local_7e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87268;
  }
  if (local_7c0 == alStack_7d8) {
    lVar13 = 0x20;
LAB_105e87294:
    (**(code **)(*local_7c0 + lVar13))();
  }
  else if (local_7c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87294;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x24;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Persona Testing Resource Pack",0x25);
  uStack_b09 = 0x15;
  uStack_b18 = 0x6775626564;
  local_b20._0_5_ = 0x6f73726570;
  local_b20._5_3_ = 0x5f616e;
  uStack_b13 = 0x5f;
  uStack_b12 = 0x65;
  uStack_b11 = 0x6e;
  uStack_b10 = 0x61;
  uStack_b0f = 0x62;
  uStack_b0e = 0x6c;
  uStack_b0d = 0x65;
  uStack_b0c = 100;
  uStack_b0b = 0;
  local_800 = (long *)0x0;
  local_820 = (long *)0x0;
  _registerFeature(pFVar6,2,0x18,&local_e20,&local_b20,0,0,alStack_818,alStack_838);
  if (local_820 == alStack_838) {
    lVar13 = 0x20;
LAB_105e873a8:
    (**(code **)(*local_820 + lVar13))();
  }
  else if (local_820 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e873a8;
  }
  if (local_800 == alStack_818) {
    lVar13 = 0x20;
LAB_105e873d4:
    (**(code **)(*local_800 + lVar13))();
  }
  else if (local_800 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e873d4;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x26;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Persona Dressing Room Debugging",0x27);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x19;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x17;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"pesona_dr_debug_enabled",0x18);
  local_840 = (long *)0x0;
  local_860 = (long *)0x0;
  _registerFeature(pFVar6,2,0x1a,&local_e20,&local_b20,0,0,alStack_858,alStack_878);
  if (local_860 == alStack_878) {
    lVar13 = 0x20;
LAB_105e8753c:
    (**(code **)(*local_860 + lVar13))();
  }
  else if (local_860 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8753c;
  }
  if (local_840 == alStack_858) {
    lVar13 = 0x20;
LAB_105e87568:
    (**(code **)(*local_840 + lVar13))();
  }
  else if (local_840 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87568;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x40);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000040;
  uStack_e18 = 0x3f;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Persona fail to load character test during fresh sign-in",0x40);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x23;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"persona_fail_character_test_enabled",0x24);
  local_880 = (long *)0x0;
  local_8a0 = (long *)0x0;
  _registerFeature(pFVar6,2,0x1b,&local_e20,&local_b20,0,0,alStack_898,alStack_8b8);
  if (local_8a0 == alStack_8b8) {
    lVar13 = 0x20;
LAB_105e876fc:
    (**(code **)(*local_8a0 + lVar13))();
  }
  else if (local_8a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e876fc;
  }
  if (local_880 == alStack_898) {
    lVar13 = 0x20;
LAB_105e87728:
    (**(code **)(*local_880 + lVar13))();
  }
  else if (local_880 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87728;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar7,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar7 >> 0x28);
  uStack_b10 = 0x38;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x34;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar7,"Enable ItemStackNetManager (requires server restart)",0x35);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x20);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x20;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x1d;
  uStack_db2 = 0;
  builtin_strncpy((char *)((long)ppuVar9 + 0x15),"_manager",8);
  builtin_strncpy((char *)((long)ppuVar9 + 0xd),"tack_net",8);
  ppuVar9[1] = (undefined *)0x636174735f6d6574;
  *ppuVar9 = (undefined *)0x695f656c62616e65;
  *(char *)((long)ppuVar9 + 0x1d) = '\0';
  local_8c0 = (long *)0x0;
  local_dc0 = ppuVar9;
  puVar10 = (undefined4 *)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,4);
  if ((puVar10 == (undefined4 *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puVar1 = puVar10 + 1;
  *puVar10 = 0x2b;
  local_e20._0_6_ = SUB86(pFVar6,0);
  uVar2 = (undefined6)local_e20;
  local_e20._6_1_ = (undefined1)((ulong)pFVar6 >> 0x30);
  uVar3 = local_e20._6_1_;
  local_e20._7_1_ = (undefined1)((ulong)pFVar6 >> 0x38);
  uVar4 = local_e20._7_1_;
  uStack_e18 = SUB86(puVar10,0);
  uStack_e12 = (undefined1)((ulong)puVar10 >> 0x30);
  uStack_e11 = (undefined1)((ulong)puVar10 >> 0x38);
  puStack_df0 = (undefined4 *)0x0;
  local_e00 = (undefined **)0x0;
  local_df8 = (FeatureToggles *)0x0;
  local_8e0 = (long *)0x0;
  uStack_e10 = puVar1;
  local_e08 = (long *)puVar1;
  plVar11 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x40);
  if ((plVar11 == (long *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  *plVar11 = (long)&PTR____func_10fbdb3b0;
  plVar11[1] = (long)pFVar6;
  plVar11[2] = (long)puVar10;
  plVar11[3] = (long)puVar1;
  plVar11[4] = (long)puVar1;
  plVar11[5] = 0;
  plVar11[6] = 0;
  plVar11[7] = 0;
  local_8e0 = plVar11;
  _registerFeature(pFVar6,0,0x23,&local_b20,&local_dc0,1,0,alStack_8d8,alStack_8f8);
  if (local_8e0 == alStack_8f8) {
    lVar13 = 0x20;
LAB_105e8799c:
    (**(code **)(*local_8e0 + lVar13))();
  }
  else if (local_8e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8799c;
  }
  if (local_8c0 == alStack_8d8) {
    lVar13 = 0x20;
LAB_105e879c8:
    (**(code **)(*local_8c0 + lVar13))();
  }
  else if (local_8c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e879c8;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x35;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable use of ContainerScreenSimulation on the client",0x36);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x22;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_client_container_simulation",0x23);
  local_918 = &PTR____func_10fbdb1a0;
  local_900 = &local_918;
  local_908 = 0x23;
  local_938 = &PTR____func_10fbdb2b0;
  local_928 = 0x23;
  local_930 = pFVar6;
  local_920 = &local_938;
  local_910 = pFVar6;
  _registerFeature(pFVar6,0,0x24,&local_e20,&local_b20,0,0x23,&local_918,&local_938);
  if (local_920 == &local_938) {
    lVar13 = 0x20;
LAB_105e87b84:
    (**(code **)((long)*local_920 + lVar13))();
  }
  else if (local_920 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87b84;
  }
  if (local_900 == &local_918) {
    lVar13 = 0x20;
LAB_105e87bb0:
    (**(code **)((long)*local_900 + lVar13))();
  }
  else if (local_900 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87bb0;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x48);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000048;
  uStack_e18 = 0x41;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Verbose Item Transaction logging (requires server restart)",0x42);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1f;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_item_transaction_logging",0x20);
  local_940 = (long *)0x0;
  local_960 = (long *)0x0;
  _registerFeature(pFVar6,0,0x25,&local_e20,&local_b20,0,0,alStack_958,alStack_978);
  if (local_960 == alStack_978) {
    lVar13 = 0x20;
LAB_105e87d34:
    (**(code **)(*local_960 + lVar13))();
  }
  else if (local_960 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87d34;
  }
  if (local_940 == alStack_958) {
    lVar13 = 0x20;
LAB_105e87d60:
    (**(code **)(*local_940 + lVar13))();
  }
  else if (local_940 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87d60;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1a;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Movement Prediction",0x1b);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x20;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x1a;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_movement_prediction",0x1b);
  local_980 = (long *)0x0;
  local_9a0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x26,&local_e20,&local_b20,1,0,alStack_998,alStack_9b8);
  if (local_9a0 == alStack_9b8) {
    lVar13 = 0x20;
LAB_105e87edc:
    (**(code **)(*local_9a0 + lVar13))();
  }
  else if (local_9a0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87edc;
  }
  if (local_980 == alStack_998) {
    lVar13 = 0x20;
LAB_105e87f08:
    (**(code **)(*local_980 + lVar13))();
  }
  else if (local_980 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e87f08;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x40);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000040;
  uStack_e18 = 0x3a;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Movement Prediction Debug Logging (may impact perf)",0x3b);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x30;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x28;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_movement_prediction_debug_logging",0x29);
  local_9c0 = (long *)0x0;
  local_9e0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x27,&local_e20,&local_b20,0,0,alStack_9d8,alStack_9f8);
  if (local_9e0 == alStack_9f8) {
    lVar13 = 0x20;
LAB_105e88090:
    (**(code **)(*local_9e0 + lVar13))();
  }
  else if (local_9e0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88090;
  }
  if (local_9c0 == alStack_9d8) {
    lVar13 = 0x20;
LAB_105e880bc:
    (**(code **)(*local_9c0 + lVar13))();
  }
  else if (local_9c0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e880bc;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x23;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Spatial Packet Optimizations",0x24);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x23;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_spatial_packet_optimizations",0x24);
  local_a00 = (long *)0x0;
  local_a20 = (long *)0x0;
  _registerFeature(pFVar6,0,0x28,&local_e20,&local_b20,1,0,alStack_a18,alStack_a38);
  if (local_a20 == alStack_a38) {
    lVar13 = 0x20;
LAB_105e88240:
    (**(code **)(*local_a20 + lVar13))();
  }
  else if (local_a20 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88240;
  }
  if (local_a00 == alStack_a18) {
    lVar13 = 0x20;
LAB_105e8826c:
    (**(code **)(*local_a00 + lVar13))();
  }
  else if (local_a00 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8826c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x23;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Predicted Movement Component",0x24);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x22;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_predicted_movment_component",0x23);
  local_a40 = (long *)0x0;
  local_a60 = (long *)0x0;
  _registerFeature(pFVar6,0,0x29,&local_e20,&local_b20,0,0,alStack_a58,alStack_a78);
  if (local_a60 == alStack_a78) {
    lVar13 = 0x20;
LAB_105e883ec:
    (**(code **)(*local_a60 + lVar13))();
  }
  else if (local_a60 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e883ec;
  }
  if (local_a40 == alStack_a58) {
    lVar13 = 0x20;
LAB_105e88418:
    (**(code **)(*local_a40 + lVar13))();
  }
  else if (local_a40 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88418;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x48);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar7,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar7 >> 0x28);
  uStack_b10 = 0x48;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x40;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar7,"Enable Server Auth Block Breaking (requires ItemStackNetManager)",0x41);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x28);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x28;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x21;
  uStack_db2 = 0;
  *(undefined2 *)(ppuVar9 + 4) = 0x67;
  ppuVar9[1] = (undefined *)0x75615f7265767265;
  *ppuVar9 = (undefined *)0x735f656c62616e65;
  ppuVar9[3] = (undefined *)0x6e696b616572625f;
  ppuVar9[2] = (undefined *)0x6b636f6c625f6874;
  local_dc0 = ppuVar9;
  ppuVar12 = (undefined **)
             (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                         0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,4);
  if ((ppuVar12 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puVar10 = (undefined4 *)((long)ppuVar12 + 4);
  *(undefined4 *)ppuVar12 = 0x23;
  local_e08 = (long *)0x0;
  uStack_e10 = (undefined4 *)0x0;
  uStack_e18 = 0;
  uStack_e12 = 0;
  uStack_e11 = 0;
  local_a80 = (long *)0x0;
  local_e20._0_6_ = uVar2;
  local_e20._6_1_ = uVar3;
  local_e20._7_1_ = uVar4;
  local_e00 = ppuVar12;
  local_df8 = (FeatureToggles *)puVar10;
  puStack_df0 = puVar10;
  plVar11 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x40);
  if ((plVar11 == (long *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  *plVar11 = (long)&PTR____func_10fbdb230;
  plVar11[1] = (long)pFVar6;
  plVar11[2] = 0;
  plVar11[3] = 0;
  plVar11[4] = 0;
  plVar11[5] = (long)ppuVar12;
  plVar11[6] = (long)puVar10;
  plVar11[7] = (long)puVar10;
  local_a80 = plVar11;
  ppuVar12 = (undefined **)
             (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                         0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker,4);
  if ((ppuVar12 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puVar10 = (undefined4 *)((long)ppuVar12 + 4);
  *(undefined4 *)ppuVar12 = 0x23;
  local_e08 = (long *)0x0;
  uStack_e10 = (undefined4 *)0x0;
  uStack_e18 = 0;
  uStack_e12 = 0;
  uStack_e11 = 0;
  local_aa0 = (long *)0x0;
  local_e20._0_6_ = uVar2;
  local_e20._6_1_ = uVar3;
  local_e20._7_1_ = uVar4;
  local_e00 = ppuVar12;
  local_df8 = (FeatureToggles *)puVar10;
  puStack_df0 = puVar10;
  plVar11 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x40);
  if ((plVar11 == (long *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  *plVar11 = (long)&PTR____func_10fbdb3b0;
  plVar11[1] = (long)pFVar6;
  plVar11[2] = 0;
  plVar11[3] = 0;
  plVar11[4] = 0;
  plVar11[5] = (long)ppuVar12;
  plVar11[6] = (long)puVar10;
  plVar11[7] = (long)puVar10;
  local_aa0 = plVar11;
  _registerFeature(pFVar6,0,0x2b,&local_b20,&local_dc0,1,0x23,alStack_a98,alStack_ab8);
  if (local_aa0 == alStack_ab8) {
    lVar13 = 0x20;
LAB_105e88768:
    (**(code **)(*local_aa0 + lVar13))();
  }
  else if (local_aa0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88768;
  }
  if (local_a80 == alStack_a98) {
    lVar13 = 0x20;
LAB_105e88794:
    (**(code **)(*local_a80 + lVar13))();
  }
  else if (local_a80 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88794;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x20;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable Extra Achievement Logging",0x21);
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_b20._0_5_ = SUB85(pcVar8,0);
  local_b20._5_3_ = (undefined3)((ulong)pcVar8 >> 0x28);
  uStack_b10 = 0x28;
  uStack_b0f = 0;
  uStack_b0e = 0;
  uStack_b0d = 0;
  uStack_b0c = 0;
  uStack_b0b = 0;
  uStack_b0a = 0;
  uStack_b09 = 0x80;
  uStack_b18 = 0x20;
  uStack_b13 = 0;
  uStack_b12 = 0;
  uStack_b11 = 0;
  builtin_strncpy(pcVar8,"enable_extra_achievement_logging",0x21);
  local_ac0 = (long *)0x0;
  local_ae0 = (long *)0x0;
  _registerFeature(pFVar6,0,0x2c,&local_e20,&local_b20,0,0,alStack_ad8,alStack_af8);
  if (local_ae0 == alStack_af8) {
    lVar13 = 0x20;
LAB_105e88908:
    (**(code **)(*local_ae0 + lVar13))();
  }
  else if (local_ae0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88908;
  }
  if (local_ac0 == alStack_ad8) {
    lVar13 = 0x20;
LAB_105e88934:
    (**(code **)(*local_ac0 + lVar13))();
  }
  else if (local_ac0 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88934;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  local_b20._0_5_ = 0x10fbdb0a0;
  local_b20._5_3_ = 0;
  uStack_b18 = SUB85(pFVar6,0);
  uStack_b13 = (undefined1)((ulong)pFVar6 >> 0x28);
  local_b08 = &local_b20;
  uStack_e10 = (undefined4 *)CONCAT17(0x14,(undefined7)uStack_e10);
  uStack_e18 = 0x6576654c206c;
  uStack_e12 = 0x6c;
  uStack_e11 = 0x43;
  local_e20._0_6_ = 0x4620646e6553;
  local_e20._6_1_ = 0x75;
  local_e20._7_1_ = 0x6c;
  uStack_e10 = (undefined4 *)CONCAT35(uStack_e10._5_3_,0x6b6e7568);
  uStack_da9 = 0x14;
  uStack_db0 = 0x7568;
  uStack_dae = 0x6b6e;
  uStack_db8 = 0x6576656c5f6c;
  uStack_db2 = 0x436c;
  local_dc0 = (undefined **)0x6c75665f646e6573;
  uStack_dac = 0;
  local_b28 = (long *)0x0;
  local_b60 = &PTR____func_10fbdb0a0;
  local_b58 = pFVar6;
  local_b48 = &local_b60;
  uStack_b12 = uVar3;
  uStack_b11 = uVar4;
  _registerFeature(pFVar6,0,0x30,&local_e20,&local_dc0,0,0,alStack_b40,&local_b60);
  if (local_b48 == &local_b60) {
    lVar13 = 0x20;
LAB_105e88a1c:
    (**(code **)((long)*local_b48 + lVar13))();
  }
  else if (local_b48 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88a1c;
  }
  if (local_b28 == alStack_b40) {
    lVar13 = 0x20;
LAB_105e88a48:
    (**(code **)(*local_b28 + lVar13))();
  }
  else if (local_b28 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88a48;
  }
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)&DAT_8000000000000030;
  uStack_e18 = 0x29;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Force Client Side Generation (everywhere)",0x2a);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x20);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x20;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x1c;
  uStack_db2 = 0;
  ppuVar9[1] = (undefined *)0x6469735f746e6569;
  *ppuVar9 = (undefined *)0x6c635f6563726f66;
  builtin_strncpy((char *)((long)ppuVar9 + 0x14),"neration",8);
  builtin_strncpy((char *)((long)ppuVar9 + 0xc),"_side_ge",8);
  *(char *)((long)ppuVar9 + 0x1c) = '\0';
  local_b68 = (long *)0x0;
  local_b88 = (long *)0x0;
  local_dc0 = ppuVar9;
  if (local_b08 != (long *)0x0) {
    if (local_b08 == &local_b20) {
      local_b88 = local_ba0;
      (**(code **)(*local_b08 + 0x18))(local_b08,local_ba0);
    }
    else {
      local_b88 = (long *)(**(code **)(*local_b08 + 0x10))();
    }
  }
  _registerFeature(pFVar6,0,0x34,&local_e20,&local_dc0,0,0,alStack_b80,local_ba0);
  if (local_b88 == local_ba0) {
    lVar13 = 0x20;
LAB_105e88be0:
    (**(code **)(*local_b88 + lVar13))();
  }
  else if (local_b88 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88be0;
  }
  if (local_b68 == alStack_b80) {
    lVar13 = 0x20;
LAB_105e88c0c:
    (**(code **)(*local_b68 + lVar13))();
  }
  else if (local_b68 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88c0c;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000028;
  uStack_e18 = 0x24;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable 32-bit Hash Block Network IDs",0x25);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x20);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x20;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x1c;
  uStack_db2 = 0;
  ppuVar9[1] = (undefined *)0x64695f6b726f7774;
  *ppuVar9 = (undefined *)0x656e5f6b636f6c62;
  builtin_strncpy((char *)((long)ppuVar9 + 0x14),"e_hashes",8);
  builtin_strncpy((char *)((long)ppuVar9 + 0xc),"k_ids_ar",8);
  *(char *)((long)ppuVar9 + 0x1c) = '\0';
  local_ba8 = (long *)0x0;
  local_bc8 = (long *)0x0;
  local_dc0 = ppuVar9;
  if (local_b08 != (long *)0x0) {
    if (local_b08 == &local_b20) {
      local_bc8 = local_be0;
      (**(code **)(*local_b08 + 0x18))(local_b08,local_be0);
    }
    else {
      local_bc8 = (long *)(**(code **)(*local_b08 + 0x10))();
    }
  }
  _registerFeature(pFVar6,0,0x37,&local_e20,&local_dc0,1,0,alStack_bc0,local_be0);
  if (local_bc8 == local_be0) {
    lVar13 = 0x20;
LAB_105e88dc8:
    (**(code **)(*local_bc8 + lVar13))();
  }
  else if (local_bc8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88dc8;
  }
  if (local_ba8 == alStack_bc0) {
    lVar13 = 0x20;
LAB_105e88df4:
    (**(code **)(*local_ba8 + lVar13))();
  }
  else if (local_ba8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88df4;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x48);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000048;
  uStack_e18 = 0x40;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Enable ClientRemote Animation Group use (requires level restart)",0x41);
  uStack_da9 = 0x14;
  uStack_db0 = 0x6f6d;
  uStack_dae = 0x6574;
  uStack_db8 = 0x5f746e65696c;
  uStack_db2 = 0x6572;
  local_dc0 = (undefined **)0x635f656c62616e65;
  uStack_dac = 0;
  local_be8 = (long *)0x0;
  local_c08 = (long *)0x0;
  _registerFeature(pFVar6,0,0x33,&local_e20,&local_dc0,1,0,alStack_c00,alStack_c20);
  if (local_c08 == alStack_c20) {
    lVar13 = 0x20;
LAB_105e88f1c:
    (**(code **)(*local_c08 + lVar13))();
  }
  else if (local_c08 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88f1c;
  }
  if (local_be8 == alStack_c00) {
    lVar13 = 0x20;
LAB_105e88f48:
    (**(code **)(*local_be8 + lVar13))();
  }
  else if (local_be8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e88f48;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x40);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000040;
  uStack_e18 = 0x3b;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Re-enables the announcement modal in during automation runs",0x3c);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x20);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x20;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x1b;
  uStack_db2 = 0;
  ppuVar9[1] = (undefined *)0x636e756f6e6e615f;
  *ppuVar9 = (undefined *)0x7373657270707573;
  builtin_strncpy((char *)((long)ppuVar9 + 0x13),"nt_modal",8);
  builtin_strncpy((char *)((long)ppuVar9 + 0xb),"nounceme",8);
  *(char *)((long)ppuVar9 + 0x1b) = '\0';
  local_c28 = (long *)0x0;
  local_c48 = (long *)0x0;
  local_dc0 = ppuVar9;
  _registerFeature(pFVar6,0,0x35,&local_e20,&local_dc0,0,0,alStack_c40,alStack_c60);
  if (local_c48 == alStack_c60) {
    lVar13 = 0x20;
LAB_105e890bc:
    (**(code **)(*local_c48 + lVar13))();
  }
  else if (local_c48 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e890bc;
  }
  if (local_c28 == alStack_c40) {
    lVar13 = 0x20;
LAB_105e890e8:
    (**(code **)(*local_c28 + lVar13))();
  }
  else if (local_c28 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e890e8;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  uStack_e10 = (undefined4 *)CONCAT17(0x11,(undefined7)uStack_e10);
  uStack_e18 = 0x616f74206775;
  uStack_e12 = 0x73;
  uStack_e11 = 0x74;
  local_e20._0_6_ = 0x6420776f6853;
  local_e20._6_1_ = 0x65;
  local_e20._7_1_ = 0x62;
  uStack_e10 = (undefined4 *)CONCAT62(uStack_e10._2_6_,0x73);
  uStack_da9 = 0x11;
  uStack_db8 = 0x616f745f6775;
  uStack_db2 = 0x7473;
  local_dc0 = (undefined **)0x6265645f776f6873;
  uStack_db0 = 0x73;
  local_c68 = (long *)0x0;
  local_c88 = (long *)0x0;
  _registerFeature(pFVar6,0,0x36,&local_e20,&local_dc0,0,0,alStack_c80,alStack_ca0);
  if (local_c88 == alStack_ca0) {
    lVar13 = 0x20;
LAB_105e891a4:
    (**(code **)(*local_c88 + lVar13))();
  }
  else if (local_c88 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e891a4;
  }
  if (local_c68 == alStack_c80) {
    lVar13 = 0x20;
LAB_105e891d0:
    (**(code **)(*local_c68 + lVar13))();
  }
  else if (local_c68 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e891d0;
  }
  uStack_e10 = (undefined4 *)CONCAT17(0xf,(undefined7)uStack_e10);
  local_e20._0_6_ = 0x746369727453;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x4d;
  uStack_e18 = 0x6e656d65766f;
  uStack_e12 = 0x74;
  uStack_e11 = 0;
  uStack_db8 = 0x5f7463697274;
  local_dc0 = (undefined **)0x735f656c62616e65;
  uStack_db2 = 0x6f6d;
  uStack_db0 = 0x6576;
  uStack_dae = 0x656d;
  uStack_dac = 0x6e;
  uStack_dab = 0x74;
  uStack_daa = 0;
  uStack_da9 = 0x16;
  local_ca8 = (long *)0x0;
  local_ce0 = &PTR____func_10fbdb330;
  local_cd8 = pFVar6;
  local_cc8 = &local_ce0;
  _registerFeature(pFVar6,0,0x38,&local_e20,&local_dc0,0,0,alStack_cc0,&local_ce0);
  if (local_cc8 == &local_ce0) {
    lVar13 = 0x20;
LAB_105e89280:
    (**(code **)((long)*local_cc8 + lVar13))();
  }
  else if (local_cc8 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89280;
  }
  if (local_ca8 == alStack_cc0) {
    lVar13 = 0x20;
LAB_105e892ac:
    (**(code **)(*local_ca8 + lVar13))();
  }
  else if (local_ca8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e892ac;
  }
  uStack_e10 = (undefined4 *)CONCAT17(0xf,(undefined7)uStack_e10);
  local_e20._0_6_ = 0x746369727453;
  local_e20._6_1_ = 0x20;
  local_e20._7_1_ = 0x44;
  uStack_e18 = 0x6e756f6d7369;
  uStack_e12 = 0x74;
  uStack_e11 = 0;
  uStack_db8 = 0x5f7463697274;
  local_dc0 = (undefined **)0x735f656c62616e65;
  uStack_db2 = 0x6964;
  uStack_db0 = 0x6d73;
  uStack_dae = 0x756f;
  uStack_dac = 0x6e;
  uStack_dab = 0x74;
  uStack_daa = 0;
  uStack_da9 = 0x16;
  local_ce8 = (long *)0x0;
  local_d20 = &PTR____func_10fbdb330;
  local_d18 = pFVar6;
  local_d08 = &local_d20;
  _registerFeature(pFVar6,0,0x39,&local_e20,&local_dc0,0,0,alStack_d00,&local_d20);
  if (local_d08 == &local_d20) {
    lVar13 = 0x20;
LAB_105e89354:
    (**(code **)((long)*local_d08 + lVar13))();
  }
  else if (local_d08 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89354;
  }
  if (local_ce8 == alStack_d00) {
    lVar13 = 0x20;
LAB_105e89380:
    (**(code **)(*local_ce8 + lVar13))();
  }
  else if (local_ce8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89380;
  }
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000020;
  uStack_e18 = 0x1a;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Strict Entity Interactions",0x1b);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x28);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x28;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x21;
  uStack_db2 = 0;
  ppuVar9[1] = (undefined *)0x6e655f7463697274;
  *ppuVar9 = (undefined *)0x735f656c62616e65;
  ppuVar9[3] = (undefined *)0x6e6f697463617265;
  ppuVar9[2] = (undefined *)0x746e695f79746974;
  *(undefined2 *)(ppuVar9 + 4) = 0x73;
  local_d28 = (long *)0x0;
  local_d60 = &PTR____func_10fbdb330;
  local_dc0 = ppuVar9;
  local_d58 = pFVar6;
  local_d48 = &local_d60;
  _registerFeature(pFVar6,0,0x3a,&local_e20,&local_dc0,0,0,alStack_d40,&local_d60);
  if (local_d48 == &local_d60) {
    lVar13 = 0x20;
LAB_105e894d8:
    (**(code **)((long)*local_d48 + lVar13))();
  }
  else if (local_d48 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e894d8;
  }
  if (local_d28 == alStack_d40) {
    lVar13 = 0x20;
LAB_105e89504:
    (**(code **)(*local_d28 + lVar13))();
  }
  else if (local_d28 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89504;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_e20._0_6_ = SUB86(pcVar7,0);
  local_e20._6_1_ = (undefined1)((ulong)pcVar7 >> 0x30);
  local_e20._7_1_ = (undefined1)((ulong)pcVar7 >> 0x38);
  uStack_e10 = (undefined4 *)0x8000000000000038;
  uStack_e18 = 0x35;
  uStack_e12 = 0;
  uStack_e11 = 0;
  builtin_strncpy(pcVar7,"Allowing Overriding of V2 Data Driven Render Pipeline",0x36);
  ppuVar9 = (undefined **)
            (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker +
                        0x10))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x28);
  if ((ppuVar9 == (undefined **)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_db0 = 0x28;
  uStack_dae = 0;
  uStack_dac = 0;
  uStack_dab = 0;
  uStack_daa = 0;
  uStack_da9 = 0x80;
  uStack_db8 = 0x26;
  uStack_db2 = 0;
  ppuVar9[1] = (undefined *)0x7461645f776f6c6c;
  *ppuVar9 = (undefined *)0x615f656c62616e65;
  ppuVar9[3] = (undefined *)0x657265646e65725f;
  ppuVar9[2] = (undefined *)0x6e65766972645f61;
  builtin_strncpy((char *)((long)ppuVar9 + 0x1e),"rer_v2_2",8);
  *(char *)((long)ppuVar9 + 0x26) = '\0';
  local_d68 = (long *)0x0;
  local_da0 = &PTR____func_10fbdb330;
  local_dc0 = ppuVar9;
  local_d98 = pFVar6;
  local_d88 = &local_da0;
  _registerFeature(pFVar6,0,0x3c,&local_e20,&local_dc0,1,0,alStack_d80,&local_da0);
  if (local_d88 == &local_da0) {
    lVar13 = 0x20;
LAB_105e89690:
    (**(code **)((long)*local_d88 + lVar13))();
  }
  else if (local_d88 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89690;
  }
  if (local_d68 == alStack_d80) {
    lVar13 = 0x20;
LAB_105e896bc:
    (**(code **)(*local_d68 + lVar13))();
  }
  else if (local_d68 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e896bc;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,ppuVar9);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  local_dc0 = &PTR____func_10fbdb330;
  uStack_db2 = (undefined2)((ulong)pFVar6 >> 0x30);
  local_da8 = &local_dc0;
  local_de0 = &PTR____func_10fbdb2b0;
  local_dc8 = &local_de0;
  uStack_dd0 = 0x3c;
  local_e08 = &local_e20;
  local_e20._0_6_ = 0x10fbdb330;
  local_e20._6_1_ = 0;
  local_e20._7_1_ = 0;
  local_e00 = &PTR____func_10fbdb2b0;
  puStack_df0 = (undefined4 *)0x3c;
  uStack_e18 = uVar2;
  uStack_e12 = uVar3;
  uStack_e11 = uVar4;
  local_df8 = pFVar6;
  local_de8 = &local_e00;
  local_dd8 = pFVar6;
  uStack_db8 = uVar2;
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_f68 = (undefined1 *)0x8000000000000028;
  local_f70 = 0x27;
  builtin_strncpy(pcVar7,"Override V2 Data Driven Render Pipeline",0x28);
  local_f78 = pcVar7;
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_f80 = 0x8000000000000028;
  acStack_f88[0] = ' ';
  acStack_f88[1] = '\0';
  acStack_f88[2] = '\0';
  acStack_f88[3] = '\0';
  acStack_f88[4] = '\0';
  acStack_f88[5] = '\0';
  acStack_f88[6] = '\0';
  acStack_f88[7] = '\0';
  builtin_strncpy(pcVar8,"enable_data_driven_renderer_v2_2",0x21);
  local_e28 = (long *)0x0;
  local_e88 = &local_ea0;
  local_ea0 = &PTR____func_10fbdb330;
  local_e80 = &PTR____func_10fbdb2b0;
  local_e78 = local_df8;
  uStack_e70 = (ulong)puStack_df0 & 0xffffffff;
  local_e48 = (long *)0x0;
  local_f90 = pcVar8;
  pFStack_e98 = pFVar6;
  local_e68 = &local_e80;
  plVar11 = (long *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                 mAllocatorAndTracker + 0x10))
                              (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker,0x48);
  if ((plVar11 == (long *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  *plVar11 = (long)&PTR____func_10fbdb120;
  plVar11[1] = (long)&PTR____func_10fbdb330;
  plVar11[4] = (long)(plVar11 + 1);
  plVar11[5] = (long)&PTR____func_10fbdb2b0;
  plVar11[2] = (long)pFVar6;
  plVar11[8] = (long)(plVar11 + 5);
  plVar11[7] = uStack_e70;
  plVar11[6] = (long)local_e78;
  *(undefined4 *)((long)plVar11 + 0x3c) = 0;
  local_e48 = plVar11;
  _registerFeature(pFVar6,0,0x3b,&local_f78,&local_f90,1,0,alStack_e40,alStack_e60);
  if (local_e48 == alStack_e60) {
    lVar13 = 0x20;
LAB_105e8994c:
    (**(code **)(*local_e48 + lVar13))();
  }
  else if (local_e48 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e8994c;
  }
  if (local_e68 == &local_e80) {
    lVar13 = 0x20;
LAB_105e89974:
    (**(code **)((long)*local_e68 + lVar13))();
  }
  else if (local_e68 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89974;
  }
  if (local_e88 == &local_ea0) {
    lVar13 = 0x20;
LAB_105e899a0:
    (**(code **)((long)*local_e88 + lVar13))();
  }
  else if (local_e88 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e899a0;
  }
  if (local_e28 == alStack_e40) {
    lVar13 = 0x20;
LAB_105e899cc:
    (**(code **)(*local_e28 + lVar13))();
  }
  else if (local_e28 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e899cc;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_f68 = (undefined1 *)0x8000000000000038;
  local_f70 = 0x37;
  builtin_strncpy(pcVar7,"Override to enable Granite Bay with Performance presets",0x38);
  local_f78 = pcVar7;
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_f80 = 0x8000000000000019;
  acStack_f88[0] = '\x17';
  acStack_f88[1] = '\0';
  acStack_f88[2] = '\0';
  acStack_f88[3] = '\0';
  acStack_f88[4] = '\0';
  acStack_f88[5] = '\0';
  acStack_f88[6] = '\0';
  acStack_f88[7] = '\0';
  builtin_strncpy(pcVar8,"granite_bay_performance",0x18);
  local_ea8 = (long *)0x0;
  local_ee0 = &PTR____func_10fbdb330;
  local_f90 = pcVar8;
  pFStack_ed8 = pFVar6;
  local_ec8 = &local_ee0;
  _registerFeature(pFVar6,0,0x3d,&local_f78,&local_f90,0,0,alStack_ec0,&local_ee0);
  if (local_ec8 == &local_ee0) {
    lVar13 = 0x20;
LAB_105e89b5c:
    (**(code **)((long)*local_ec8 + lVar13))();
  }
  else if (local_ec8 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89b5c;
  }
  if (local_ea8 == alStack_ec0) {
    lVar13 = 0x20;
LAB_105e89b88:
    (**(code **)(*local_ea8 + lVar13))();
  }
  else if (local_ea8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89b88;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_f68 = (undefined1 *)0x8000000000000038;
  local_f70 = 0x32;
  builtin_strncpy(pcVar7,"Override to enable Granite Bay with Visual presets",0x33);
  uStack_f80 = CONCAT17(0x12,(undefined7)uStack_f80);
  builtin_strncpy(acStack_f88,"bay_visu",8);
  local_f90 = (char *)0x5f6574696e617267;
  uStack_f80 = CONCAT53(uStack_f80._3_5_,0x6c61);
  local_ee8 = (long *)0x0;
  local_f20 = &PTR____func_10fbdb330;
  local_f78 = pcVar7;
  pFStack_f18 = pFVar6;
  local_f08 = &local_f20;
  _registerFeature(pFVar6,0,0x3e,&local_f78,&local_f90,0,0,alStack_f00,&local_f20);
  if (local_f08 == &local_f20) {
    lVar13 = 0x20;
LAB_105e89cbc:
    (**(code **)((long)*local_f08 + lVar13))();
  }
  else if (local_f08 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89cbc;
  }
  if (local_ee8 == alStack_f00) {
    lVar13 = 0x20;
LAB_105e89ce8:
    (**(code **)(*local_ee8 + lVar13))();
  }
  else if (local_ee8 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89ce8;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  pcVar7 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar7 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_f68 = &DAT_8000000000000030;
  local_f70 = 0x2f;
  builtin_strncpy(pcVar7,"Enable Jigsaw Structure Blueprint serialization",0x30);
  local_f78 = pcVar7;
  pcVar8 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar8 == (char *)0x0) &&
     (iVar5 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar5 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_f80 = 0x8000000000000028;
  acStack_f88[0] = '!';
  acStack_f88[1] = '\0';
  acStack_f88[2] = '\0';
  acStack_f88[3] = '\0';
  acStack_f88[4] = '\0';
  acStack_f88[5] = '\0';
  acStack_f88[6] = '\0';
  acStack_f88[7] = '\0';
  builtin_strncpy(pcVar8,"enable_jigsaw_structure_blueprint",0x22);
  local_f28 = (long *)0x0;
  local_f60 = &PTR____func_10fbdb330;
  local_f90 = pcVar8;
  pFStack_f58 = pFVar6;
  local_f48 = &local_f60;
  _registerFeature(pFVar6,0,0x40,&local_f78,&local_f90,0,0,alStack_f40,&local_f60);
  if (local_f48 == &local_f60) {
    lVar13 = 0x20;
LAB_105e89e58:
    (**(code **)((long)*local_f48 + lVar13))();
  }
  else if (local_f48 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89e58;
  }
  if (local_f28 == alStack_f40) {
    lVar13 = 0x20;
LAB_105e89e84:
    (**(code **)(*local_f28 + lVar13))();
  }
  else if (local_f28 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89e84;
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar8);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar7);
  if (local_de8 == &local_e00) {
    lVar13 = 0x20;
LAB_105e89ed4:
    (**(code **)((long)*local_de8 + lVar13))();
  }
  else if (local_de8 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89ed4;
  }
  if (local_e08 == &local_e20) {
    lVar13 = 0x20;
LAB_105e89f00:
    (**(code **)(*local_e08 + lVar13))();
  }
  else if (local_e08 != (long *)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89f00;
  }
  if (local_dc8 == &local_de0) {
    lVar13 = 0x20;
LAB_105e89f2c:
    (**(code **)((long)*local_dc8 + lVar13))();
  }
  else if (local_dc8 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89f2c;
  }
  if (local_da8 == &local_dc0) {
    lVar13 = 0x20;
LAB_105e89f58:
    (**(code **)((long)*local_da8 + lVar13))();
  }
  else if (local_da8 != (undefined ***)0x0) {
    lVar13 = 0x28;
    goto LAB_105e89f58;
  }
  if (local_b08 == &local_b20) {
    lVar13 = 0x20;
  }
  else {
    if (local_b08 == (long *)0x0) goto LAB_105e89f90;
    lVar13 = 0x28;
  }
  (**(code **)(*local_b08 + lVar13))();
LAB_105e89f90:
  if (*(long *)PTR____stack_chk_guard_10f7e80f8 != local_78) {
                    /* WARNING: Subroutine does not return */
    ___stack_chk_fail();
  }
  return;
}

