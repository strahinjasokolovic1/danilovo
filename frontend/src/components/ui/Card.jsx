import { forwardRef } from 'react';

// bela kartica sa suptilnom ivicom — osnovni gradivni blok layout-a
const Card = forwardRef(function Card({ as: Tag = 'div', className = '', children, ...props }, ref) {
  return (
    <Tag
      ref={ref}
      className={`bg-surface-container-lowest border border-outline-variant rounded-xl ${className}`}
      {...props}
    >
      {children}
    </Tag>
  );
});

export default Card;
