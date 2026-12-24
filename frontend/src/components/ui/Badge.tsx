import type { ReactNode } from 'react';

type BadgeTone = 'neutral' | 'emerald' | 'red' | 'amber' | 'indigo' | 'violet';

const TONE_MAP: Record<BadgeTone, string> = {
  neutral: 'border-slate-700/80 bg-slate-800/60 text-slate-300',
  emerald: 'border-emerald-500/25 bg-emerald-500/10 text-emerald-400',
  red: 'border-red-500/25 bg-red-500/10 text-red-400',
  amber: 'border-amber-500/25 bg-amber-500/10 text-amber-400',
  indigo: 'border-indigo-500/25 bg-indigo-500/10 text-indigo-300',
  violet: 'border-violet-500/25 bg-violet-500/10 text-violet-300',
};

export function Badge({ tone = 'neutral', children }: { tone?: BadgeTone; children: ReactNode }) {
  return (
    <span
      className={`inline-flex items-center gap-1 rounded-md border px-2 py-0.5 text-[11px] font-medium tracking-wide ${TONE_MAP[tone]}`}
    >
      {children}
    </span>
  );
}
