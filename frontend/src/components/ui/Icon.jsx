// Material Symbols ikonica — tanak omotač oko font ikonice
export default function Icon({ name, className = '', fill = false, size, style }) {
  return (
    <span
      className={`material-symbols-outlined${fill ? ' fill' : ''} ${className}`}
      style={{ ...(size ? { fontSize: size } : null), ...style }}
      aria-hidden="true"
    >
      {name}
    </span>
  );
}
