interface ProgressBarProps {
  percent: number;
  tone?: 'emerald' | 'amber' | 'red' | 'indigo' | 'violet' | 'custom';
  customColor?: string;
  height?: 'sm' | 'md';
}

const COLOR_CLASS: Record<string, string> = {
  emerald: 'bg-emerald-500',
  amber: 'bg-amber-500',
  red: 'bg-red-500',
  indigo: 'bg-indigo-500',
  violet: 'bg-violet-500',
};

export function ProgressBar({ percent, tone = 'indigo', customColor, height = 'sm' }: ProgressBarProps) {
  const clamped = Math.max(0, Math.min(100, Number.isFinite(percent) ? percent : 0));
  const hClass = height === 'md' ? 'h-2' : 'h-1.5';

  return (
    <div className={`w-full overflow-hidden rounded-full bg-[#1E293B] ${hClass}`}>
      <div
        className={`${hClass} rounded-full transition-all duration-300 ${tone === 'custom' ? '' : COLOR_CLASS[tone]}`}
        style={{
          width: `${clamped}%`,
          ...(tone === 'custom' && customColor ? { backgroundColor: customColor } : {}),
        }}
      />
    </div>
  );
}
