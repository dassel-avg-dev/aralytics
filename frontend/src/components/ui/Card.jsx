const VARIANTS = {
  elevated:
    'bg-surface-container-lowest shadow-[0_2px_6px_rgba(24,27,51,0.08),0_16px_36px_-6px_rgba(24,27,51,0.14),0_6px_16px_-2px_rgba(66,46,194,0.10)] dark:shadow-[0_10px_32px_rgba(0,0,0,0.45)]',
  tinted: 'bg-surface-container',
  subtle: 'bg-surface-container-low',
}

export default function Card({ variant = 'elevated', className = '', children, ...rest }) {
  return (
    <div
      className={`rounded-[20px] border border-outline-variant/90 dark:border-outline-variant/60 ${VARIANTS[variant] || VARIANTS.elevated} ${className}`}
      {...rest}
    >
      {children}
    </div>
  )
}
