import Icon from './Icon';

// zaobljeni „pill" bedž; boje se prosleđuju kroz className
export default function Badge({ className = '', icon, iconFill = false, children }) {
  return (
    <span
      className={`inline-flex items-center gap-xs px-sm py-xs rounded-full font-label-md text-label-md whitespace-nowrap ${className}`}
    >
      {icon && <Icon name={icon} fill={iconFill} className="text-[16px]" />}
      {children}
    </span>
  );
}
