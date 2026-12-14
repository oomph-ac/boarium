
/* WARNING: Removing unreachable block (ram,0x000104054fd0) */
/* flighting::ConfigurationToggles::_registerToggles(ConfigurationFlightingToggles&) */

void flighting::ConfigurationToggles::_registerToggles(ConfigurationFlightingToggles *param_1)

{
  long *plVar1;
  int iVar2;
  char *pcVar3;
  char *pcVar4;
  long lVar5;
  undefined2 local_9a;
  char *local_98;
  undefined8 local_90;
  undefined1 *puStack_88;
  char *local_80;
  undefined6 uStack_78;
  undefined2 uStack_72;
  undefined6 uStack_70;
  undefined1 uStack_6a;
  undefined1 uStack_69;
  undefined1 local_60;
  undefined2 uStack_5f;
  undefined1 uStack_5d;
  undefined1 uStack_5c;
  undefined2 uStack_5b;
  undefined1 uStack_59;
  undefined4 uStack_58;
  undefined1 uStack_54;
  undefined1 uStack_53;
  undefined1 uStack_52;
  undefined1 uStack_51;
  undefined1 uStack_50;
  undefined1 uStack_4f;
  undefined1 uStack_4e;
  undefined1 uStack_4d;
  undefined1 uStack_4c;
  undefined1 uStack_4b;
  undefined1 uStack_4a;
  undefined1 uStack_49;
  
  uStack_49 = 0xd;
  local_60 = 0x6d;
  uStack_5f = 0x2d63;
  uStack_5d = 0x6e;
  uStack_5c = 0x6e;
  uStack_5b = 0x742d;
  uStack_59 = 0x69;
  uStack_58 = 0x756f656d;
  uStack_54 = 0x74;
  uStack_53 = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x1e,10,&local_60,&local_80,&local_98);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x19;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x17;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-split-stream-android",0x18);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x24,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1e;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-pms-safety-refresh-interval",0x1f);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x2d,0xf,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x21;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-profile-image-refresh-interval",0x22);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x30,5,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x18;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-enable-memory-tracker",0x19);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x52,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1d;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-nx-low-memory-threshold-mb",0x1e);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x47,0x1ec,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x38);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  builtin_strncpy(pcVar3,"mc-data-driven-renderer-v2-actors-with-attachables",0x33);
  uStack_50 = 0x38;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x32;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x51,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1b;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-parties-refresh-interval",0x1c);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x6b,0x1e,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1f;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-server-slot-reservation-time",0x20);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x6c,3,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  uStack_49 = 7;
  local_60 = 0x70;
  uStack_5f = 0x7261;
  uStack_5d = 0x74;
  uStack_5c = 0x69;
  uStack_5b = 0x7365;
  uStack_59 = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x49,0,&local_60,&local_80,&local_98);
  uStack_49 = 0xc;
  uStack_58 = 0x74616863;
  local_60 = 0x70;
  uStack_5f = 0x7261;
  uStack_5d = 0x74;
  uStack_5c = 0x69;
  uStack_5b = 0x7365;
  uStack_59 = 0x2d;
  uStack_54 = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x4a,0,&local_60,&local_80,&local_98);
  uStack_49 = 0x15;
  uStack_58 = 0x74616863;
  uStack_54 = 0x2d;
  local_60 = 0x70;
  uStack_5f = 0x7261;
  uStack_5d = 0x74;
  uStack_5c = 0x69;
  uStack_5b = 0x7365;
  uStack_59 = 0x2d;
  uStack_53 = 0x69;
  uStack_52 = 0x6e;
  uStack_51 = 0x2d;
  uStack_50 = 0x77;
  uStack_4f = 0x6f;
  uStack_4e = 0x72;
  uStack_4d = 0x6c;
  uStack_4c = 100;
  uStack_4b = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x4b,0,&local_60,&local_80,&local_98);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1a;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"parties-chat-history-limit",0x1b);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x4c,100,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x30;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x29;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"parties-eligibility-check-for-experiences",0x2a);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x4d,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x18;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"parties-travel-to-realms",0x19);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x4e,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1d;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"parties-travel-to-experiences",0x1e);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x4f,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x25;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"parties-travel-to-third-party-servers",0x26);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x50,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x30;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x2b;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-low-memory-render-distance-reduction-pct",0x2c);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x48,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x22;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-persona-low-memory-threshold-mb",0x23);
  pcVar4 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar4 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_70 = 0x20;
  uStack_6a = 0;
  uStack_69 = 0x80;
  uStack_78 = 0x1d;
  uStack_72 = 0;
  builtin_strncpy(pcVar4,"u9personaLowMemoryThresholdMb",0x1e);
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  local_80 = pcVar4;
  ConfigurationFlightingToggles::registerToggle(param_1,0x54,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar4);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x27;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-persona-critical-memory-threshold-mb",0x28);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x55,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1e;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-persona-skin-cutoff-size-kb",0x1f);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x56,0xc00,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  uStack_49 = 0x10;
  uStack_58 = 0x6f632d74;
  uStack_54 = 0x6e;
  uStack_53 = 0x66;
  uStack_52 = 0x69;
  uStack_51 = 0x67;
  local_60 = 0x6d;
  uStack_5f = 0x2d63;
  uStack_5d = 0x70;
  uStack_5c = 0x61;
  uStack_5b = 0x6b63;
  uStack_59 = 0x65;
  uStack_50 = 0;
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_70 = 0x20;
  uStack_6a = 0;
  uStack_69 = 0x80;
  uStack_78 = 0x19;
  uStack_72 = 0;
  builtin_strncpy(pcVar3,"packetSerializationConfig",0x1a);
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  local_80 = pcVar3;
  ConfigurationFlightingToggles::registerToggle
            (param_1,0x58,&Util::EMPTY_STRING,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1e;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-new-linked-accounts-service",0x1f);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x5d,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x22;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-store-enable-use-hardware-tiers",0x23);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x5e,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1b;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"friends-drawer-on-main-menu",0x1c);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x5f,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1b;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"friends-drawer-on-game-menu",0x1c);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x60,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x22;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"friends-drawer-on-multiple-screens",0x23);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x61,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1f;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"friends-drawer-players-in-world",0x20);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x62,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1f;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"enable-send-xbl-friend-requests",0x20);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,99,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1f;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"enable-view-xbl-friend-requests",0x20);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,100,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  uStack_49 = 0x13;
  uStack_50 = 0x74;
  uStack_4f = 0x72;
  uStack_4e = 0x79;
  uStack_58 = 0x65742d74;
  uStack_54 = 0x6c;
  uStack_53 = 0x65;
  uStack_52 = 0x6d;
  uStack_51 = 0x65;
  local_60 = 0x6d;
  uStack_5f = 0x2d63;
  uStack_5d = 0x70;
  uStack_5c = 0x61;
  uStack_5b = 0x6b63;
  uStack_59 = 0x65;
  uStack_4d = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x69,0,&local_60,&local_80,&local_98);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1c;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-texture-streaming-enabled",0x1d);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x68,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  uStack_49 = 3;
  local_60 = 0x57;
  uStack_5f = 0x3031;
  uStack_5d = 0;
  uStack_78 = 0x6972742d656c;
  local_80 = (char *)0x62617369642d636d;
  uStack_72 = 0x6b63;
  uStack_70 = 0x6563692d656c;
  uStack_6a = 0;
  uStack_69 = 0x16;
  local_98 = (char *)0x0;
  local_90 = 0;
  puStack_88 = (undefined1 *)0x0;
  local_9a = 0;
  ConfigurationFlightingToggles::registerToggle
            (param_1,0x6e,&local_60,&local_80,&local_98,&local_9a);
  uStack_49 = 0;
  local_60 = 0;
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_70 = 0x28;
  uStack_6a = 0;
  uStack_69 = 0x80;
  uStack_78 = 0x20;
  uStack_72 = 0;
  builtin_strncpy(pcVar3,"mc-profiling-orchestrator-config",0x21);
  local_98 = (char *)0x0;
  local_90 = 0;
  puStack_88 = (undefined1 *)0x0;
  local_9a = 0;
  local_80 = pcVar3;
  ConfigurationFlightingToggles::registerToggle
            (param_1,0x6f,&local_60,&local_80,&local_98,&local_9a);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x20);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x20;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x1a;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-signaling-ping-interval",0x1b);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x70,0x32,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x19;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x17;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-social-drawer-hotkey",0x18);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x6a,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x27;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"enable-new-disconnect-screen-3p-servers",0x28);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x74,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  uStack_49 = 0x11;
  uStack_58 = 0x676e696c;
  uStack_54 = 0x2d;
  uStack_53 = 0x6c;
  uStack_52 = 0x6f;
  uStack_51 = 0x61;
  local_60 = 0x6d;
  uStack_5f = 0x2d63;
  uStack_5d = 0x73;
  uStack_5c = 0x69;
  uStack_5b = 0x6e67;
  uStack_59 = 0x61;
  uStack_50 = 100;
  uStack_4f = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x75,0,&local_60,&local_80,&local_98);
  uStack_58 = 0x7463656e;
  uStack_54 = 0x2d;
  uStack_53 = 0x6f;
  local_60 = 0x6d;
  uStack_5f = 0x2d63;
  uStack_5d = 0x72;
  uStack_5c = 0x65;
  uStack_5b = 0x6f63;
  uStack_59 = 0x6e;
  uStack_52 = 0x6e;
  uStack_51 = 0x2d;
  uStack_50 = 0x72;
  uStack_4f = 0x65;
  uStack_4e = 0x73;
  uStack_4d = 0x75;
  uStack_4c = 0x6d;
  uStack_4b = 0x65;
  uStack_4a = 0;
  uStack_49 = 0x16;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x76,0,&local_60,&local_80,&local_98);
  uStack_49 = 0x14;
  uStack_50 = 0x2d;
  uStack_4f = 0x6c;
  uStack_4e = 0x61;
  uStack_4d = 0x6e;
  uStack_58 = 0x77732d65;
  uStack_54 = 0x69;
  uStack_53 = 0x74;
  uStack_52 = 99;
  uStack_51 = 0x68;
  local_60 = 0x6d;
  uStack_5f = 0x2d63;
  uStack_5d = 0x65;
  uStack_5c = 0x6e;
  uStack_5b = 0x6261;
  uStack_59 = 0x6c;
  uStack_4c = 0;
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x77,0,&local_60,&local_80,&local_98);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x19);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x19;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x17;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-disable-switch-adhoc",0x18);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x7b,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x25;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-enable-spatial-packet-optimization",0x26);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x79,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x26;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-enable-predicted-movement-component",0x27);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x7a,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x30;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x2b;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-enable-experience-manifest-token-refresh",0x2c);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x7d,1,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x24;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-enable-jigsaw-structure-blueprint",0x25);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x84,0,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x25;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-online-audio-streaming-buffer-size",0x26);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x87,0x80000,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x28);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  local_60 = SUB81(pcVar3,0);
  uStack_5f = (undefined2)((ulong)pcVar3 >> 8);
  uStack_5d = (undefined1)((ulong)pcVar3 >> 0x18);
  uStack_5c = (undefined1)((ulong)pcVar3 >> 0x20);
  uStack_5b = (undefined2)((ulong)pcVar3 >> 0x28);
  uStack_59 = (undefined1)((ulong)pcVar3 >> 0x38);
  uStack_50 = 0x28;
  uStack_4f = 0;
  uStack_4e = 0;
  uStack_4d = 0;
  uStack_4c = 0;
  uStack_4b = 0;
  uStack_4a = 0;
  uStack_49 = 0x80;
  uStack_58 = 0x24;
  uStack_54 = 0;
  uStack_53 = 0;
  uStack_52 = 0;
  uStack_51 = 0;
  builtin_strncpy(pcVar3,"mc-online-audio-streaming-fetch-size",0x25);
  local_80 = (char *)0x0;
  uStack_78 = 0;
  uStack_72 = 0;
  uStack_70 = 0;
  uStack_6a = 0;
  uStack_69 = 0;
  local_98 = (char *)((ulong)local_98 & 0xffffffffffff0000);
  ConfigurationFlightingToggles::registerToggle(param_1,0x88,0x10000,&local_60,&local_80,&local_98);
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  pcVar3 = (char *)(**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::
                                mAllocatorAndTracker + 0x10))
                             (&Memory::(anonymous_namespace)::MemoryTrackerAnon::
                               mAllocatorAndTracker,0x30);
  if ((pcVar3 == (char *)0x0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  puStack_88 = &DAT_8000000000000030;
  local_90 = 0x2d;
  builtin_strncpy(pcVar3,"mc-online-audio-streaming-prefetch-multiplier",0x2e);
  local_9a = 0;
  local_98 = pcVar3;
  ::(anonymous_namespace)::FlightingTogglesAnon::generateSaveTag
            ((FlightingTogglesAnon *)&local_80,(string *)&local_98);
  lVar5 = (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x10
                      ))(&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,
                         0x28);
  if ((lVar5 == 0) &&
     (iVar2 = Bedrock::Diagnostics::handleAssert
                        ("We failed to allocate %zu bytes.","pointer || size == 0",0x25,
                         "/Users/cloudtest/vss/_work/1/s/src/base/Core/src/Memory/MemoryOperators.cpp"
                         ,"void *operator new(size_t)"), iVar2 != 0)) {
    ::(anonymous_namespace)::MemoryOperatorsAnon::crashOnOutOfMemory();
  }
  uStack_49 = 0;
  local_60 = 0;
  FloatOption::FloatOption
            ((FloatOption *)0x40000000,0xff7fffff,0x7f7fffff,0x3a83126f,lVar5,0x89,1,1,&local_60,
             &local_80);
  local_60 = (undefined1)lVar5;
  uStack_5f = (undefined2)((ulong)lVar5 >> 8);
  uStack_5d = (undefined1)((ulong)lVar5 >> 0x18);
  uStack_5c = (undefined1)((ulong)lVar5 >> 0x20);
  uStack_5b = (undefined2)((ulong)lVar5 >> 0x28);
  uStack_59 = (undefined1)((ulong)lVar5 >> 0x38);
  FlightingToggles::_registerToggle((FlightingToggles *)param_1,0x89,&local_60,&local_98,&local_9a);
  plVar1 = (long *)CONCAT17(uStack_59,
                            CONCAT25(uStack_5b,
                                     CONCAT14(uStack_5c,
                                              CONCAT13(uStack_5d,CONCAT21(uStack_5f,local_60)))));
  if (plVar1 != (long *)0x0) {
    (**(code **)(*plVar1 + 8))();
  }
  (**(code **)(Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker + 0x18))
            (&Memory::(anonymous_namespace)::MemoryTrackerAnon::mAllocatorAndTracker,pcVar3);
  return;
}

