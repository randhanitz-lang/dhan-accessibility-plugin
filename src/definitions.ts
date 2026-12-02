export interface DhanAccessibilityPlugin {
  openAccessibilitySettings(): Promise<void>;
  getStatus(): Promise<{ enabled: boolean }>;
  readScreen(): Promise<{ text: string[] }>;
  clickText(options: { text: string }): Promise<{ clicked: boolean }>;
  tap(options: { x: number; y: number }): Promise<{ performed: boolean }>;
  swipe(options: {
    startX: number;
    startY: number;
    endX: number;
    endY: number;
    duration?: number;
  }): Promise<{ performed: boolean }>;
}
