import React, { forwardRef } from 'react';

type Variant = 'primary' | 'secondary' | 'tertiary' | 'filter';
type Size = 's' | 'm' | 'l';

type ButtonProps = React.ButtonHTMLAttributes<HTMLButtonElement> & {
  /** .btn-primary / .btn-secondary / .btn-tertiary */
  variant?: Variant;
  /** h-s / h-m / h-l + 글자 크기 토큰 */
  size?: Size;
  /** 필터 선택 시 선택항목 */
  selected?: boolean;
};

const Button = forwardRef<HTMLButtonElement, ButtonProps>(
  (
    {
      className,
      variant = 'primary',
      size = 'm',
      selected,
      type,
      children,
      ...rest
    },
    ref,
  ) => {
    const variantClass =
      variant === 'primary'
        ? 'btn-primary'
        : variant === 'secondary'
          ? 'btn-secondary'
          : variant === 'tertiary'
            ? 'btn-tertiary'
            : ''; // 'filter'일 땐 비워둠

    // index.css의 사이즈 토큰(h-s/m/l, button-1/2/3)을 함께 사용
    const sizeClass =
      size === 's'
        ? 'h-s button-3'
        : size === 'l'
          ? 'h-l button-1'
          : 'h-m button-2';

    const controlClasses = ['btn', variantClass, sizeClass, className]
      .filter(Boolean)
      .join(' ');

    // 필터 항목 전용 스타일 (고정 높이 X, 리스트 아이템 형태)
    const filterSizeClass =
      size === 's'
        ? 'px-2 py-1 text-[calc(var(--fs-xs)*1px)] leading-[calc(var(--lh-m)*1px)]'
        : size === 'l'
          ? 'px-3 py-3 text-[calc(var(--fs-md)*1px)] leading-[calc(var(--lh-l)*1px)]'
          : 'px-2 py-2 text-[calc(var(--fs-sm)*1px)] leading-[calc(var(--lh-m)*1px)]';

    const filterClasses = [
      'w-full inline-flex items-center justify-center text-center',
      'rounded-xl',
      filterSizeClass,
      selected ? 'text-[var(--primary)] font-bold' : 'text-2',
      'focus:outline-none focus:ring-2 focus:ring-[var(--primary)]/20',
      '[touch-action:manipulation]',
      className,
    ]
      .filter(Boolean)
      .join(' ');

    const merged = variant === 'filter' ? filterClasses : controlClasses;

    return (
      <button ref={ref} className={merged} type={type ?? 'button'} {...rest}>
        {children}
      </button>
    );
  },
);
Button.displayName = 'Button';

export default Button;
