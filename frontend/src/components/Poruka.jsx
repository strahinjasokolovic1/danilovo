import Icon from './ui/Icon';

// inline poruka (greska/uspeh/info) — zamena za window.alert
const TIPOVI = {
  danger: { wrap: 'bg-error-container text-on-error-container border-error/30', icon: 'error' },
  success: {
    wrap: 'bg-success-container text-on-success-container border-[#bbf7d0]',
    icon: 'check_circle',
  },
  info: {
    wrap: 'bg-surface-container-low text-on-surface-variant border-outline-variant',
    icon: 'info',
  },
};

export default function Poruka({ tip = 'danger', onZatvori, children }) {
  if (!children) {
    return null;
  }
  const stil = TIPOVI[tip] ?? TIPOVI.danger;
  return (
    <div
      className={`flex items-start gap-sm rounded-xl border px-md py-sm font-body-md text-body-md ${stil.wrap}`}
      role="alert"
    >
      <Icon name={stil.icon} className="text-[20px] mt-[2px] shrink-0" />
      <div className="flex-grow">{children}</div>
      {onZatvori && (
        <button
          type="button"
          className="shrink-0 rounded-full p-xs hover:bg-black/5 transition-colors"
          aria-label="Zatvori"
          onClick={onZatvori}
        >
          <Icon name="close" className="text-[18px]" />
        </button>
      )}
    </div>
  );
}
