// zajedničke klase za input/select da izgled polja bude konzistentan
const OSNOVA =
  'w-full bg-surface border border-outline-variant rounded-lg px-sm py-sm font-body-md text-body-md text-on-background placeholder:text-on-surface-variant fon-focus transition-all disabled:opacity-60';

// omotač: labela + kontrola (+ opcioni pomoćni tekst)
export function Field({ label, htmlFor, hint, className = '', children }) {
  return (
    <div className={`flex flex-col gap-base ${className}`}>
      {label && (
        <label htmlFor={htmlFor} className="font-label-md text-label-md text-on-surface-variant">
          {label}
        </label>
      )}
      {children}
      {hint && <p className="font-caption text-caption text-on-surface-variant">{hint}</p>}
    </div>
  );
}

export function Input({ className = '', ...props }) {
  return <input className={`${OSNOVA} ${className}`} {...props} />;
}

export function Select({ className = '', children, ...props }) {
  return (
    <select className={`${OSNOVA} ${className}`} {...props}>
      {children}
    </select>
  );
}
