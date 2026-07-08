// zaglavlje admin strane: naslov + podnaslov (+ opciona akcija sa desne strane)
export default function AdminHeader({ title, subtitle, children }) {
  return (
    <header className="bg-surface-container-lowest border-b border-outline-variant py-md px-gutter flex flex-col sm:flex-row items-start sm:items-center justify-between gap-sm">
      <div>
        <h1 className="font-headline-lg text-headline-lg text-on-background">{title}</h1>
        {subtitle && (
          <p className="font-body-md text-body-md text-on-surface-variant mt-xs">{subtitle}</p>
        )}
      </div>
      {children && <div className="shrink-0">{children}</div>}
    </header>
  );
}
