// vizuelni stil (boje + ikonica) za status prijave — jedini izvor izgleda bedževa
export const STATUS_BADGE = {
  U_KREIRANJU: {
    className: 'bg-surface-container-high text-on-surface-variant',
    icon: 'edit_note',
  },
  NA_CEKANJU: {
    className: 'bg-warning-container text-on-warning-container',
    icon: 'pending',
  },
  NA_PROVERI: {
    className: 'bg-tertiary-container text-on-tertiary-container',
    icon: 'hourglass_top',
  },
  ODBIJENA: {
    className: 'bg-error-container text-on-error-container',
    icon: 'block',
  },
  PRIJAVLJEN: {
    className: 'bg-success-container text-on-success-container',
    icon: 'check_circle',
  },
  OTKAZANA: {
    className: 'bg-error-container text-on-error-container',
    icon: 'cancel',
  },
};

// podrazumevani stil ako status nije poznat (odbrambeno, da UI ne pukne)
export const STATUS_BADGE_DEFAULT = {
  className: 'bg-surface-container-high text-on-surface-variant',
  icon: 'help',
};
