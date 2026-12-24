export function Skeleton({ className = '' }: { className?: string }) {
  return <div className={`animate-pulse rounded-lg bg-[#1E293B]/70 ${className}`} />;
}

export function KpiCardSkeleton() {
  return (
    <div className="rounded-xl border border-[#1E293B] bg-[#121824] p-5">
      <Skeleton className="h-3.5 w-28" />
      <Skeleton className="mt-3.5 h-7 w-36" />
      <Skeleton className="mt-2.5 h-3 w-24" />
    </div>
  );
}

export function TableRowsSkeleton({ rows = 5 }: { rows?: number }) {
  return (
    <div className="divide-y divide-[#1E293B]/70">
      {Array.from({ length: rows }).map((_, i) => (
        <div key={i} className="flex items-center justify-between gap-4 px-5 py-3.5">
          <div className="flex items-center gap-3">
            <Skeleton className="h-8 w-8 rounded-lg" />
            <div className="space-y-1.5">
              <Skeleton className="h-3.5 w-44" />
              <Skeleton className="h-2.5 w-28" />
            </div>
          </div>
          <Skeleton className="h-4 w-24" />
        </div>
      ))}
    </div>
  );
}
