import { registerPlugin } from '@capacitor/core';
import type { DhanAccessibilityPlugin } from './definitions';

const DhanAccessibility =
  registerPlugin<DhanAccessibilityPlugin>('DhanAccessibility');

export * from './definitions';
export { DhanAccessibility };
