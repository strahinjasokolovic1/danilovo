import Icon from './Icon';

// varijante dugmadi iz FON dizajn sistema (navy paleta)
const VARIJANTE = {
  primary:
    'bg-primary-container text-on-primary hover:opacity-90 shadow-sm disabled:opacity-50',
  outline:
    'bg-transparent border border-primary-container text-primary-container hover:bg-surface-container-low disabled:opacity-50',
  ghost:
    'bg-transparent text-on-surface-variant hover:text-primary hover:bg-surface-container-low disabled:opacity-50',
  danger: 'bg-error text-on-error hover:opacity-90 disabled:opacity-50',
  'danger-outline':
    'border border-error text-error hover:bg-error-container disabled:opacity-50',
  success: 'bg-[#137333] text-white hover:opacity-90 disabled:opacity-50',
};

const VELICINE = {
  sm: 'py-xs px-sm text-label-md',
  md: 'py-sm px-md text-label-md',
  lg: 'py-sm px-lg text-label-md',
};

export default function Button({
  variant = 'primary',
  size = 'md',
  icon,
  iconRight,
  className = '',
  children,
  type = 'button',
  ...props
}) {
  return (
    <button
      type={type}
      className={`inline-flex items-center justify-center gap-xs rounded-lg font-label-md transition-all disabled:cursor-not-allowed ${VARIJANTE[variant]} ${VELICINE[size]} ${className}`}
      {...props}
    >
      {icon && <Icon name={icon} className="text-[18px]" />}
      {children}
      {iconRight && <Icon name={iconRight} className="text-[18px]" />}
    </button>
  );
}
