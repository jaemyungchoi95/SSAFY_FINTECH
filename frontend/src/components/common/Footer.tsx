// src/components/common/Footer.tsx
import React from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { CreditCard, MapPin, Home, type LucideIcon } from 'lucide-react';

type TabKey = 'quick' | 'map' | 'home';
type Tab = { key: TabKey; label: string; path: string; icon: LucideIcon };

const TABS: Tab[] = [
  { key: 'quick', label: '퀵', path: '/', icon: CreditCard },
  { key: 'map', label: '지도', path: '/map', icon: MapPin },
  { key: 'home', label: '마켓', path: '/trade', icon: Home },
];

type Props = React.HTMLAttributes<HTMLElement>;

const Footer: React.FC<Props> = ({ className }) => {
  const { pathname } = useLocation();
  const navigate = useNavigate();

  const activeKey: TabKey = pathname.startsWith('/map')
    ? 'map'
    : pathname.startsWith('/trade')
      ? 'home'
      : 'quick';

  return (
    <nav
      className={[
        'fixed bottom-0 left-1/2 -translate-x-1/2 z-50 bg-1 border-t divider-1 w-full max-w-[430px]',
        className,
      ]
        .filter(Boolean)
        .join(' ')}
      style={{ paddingBottom: 'env(safe-area-inset-bottom)' }}
      aria-label="Bottom Navigation"
    >
      <div className="grid grid-cols-3 items-center justify-items-center px-6 py-3 bg-[var(--bg-2)]">
        {TABS.map(({ key, label, path, icon: Icon }) => {
          const isActive = key === activeKey;
          return (
            <button
              key={key}
              type="button"
              onClick={() => navigate(path)}
              aria-current={isActive ? 'page' : undefined}
              className="group relative flex flex-col items-center gap-1.5"
            >
              <Icon
                aria-hidden
                size={20}
                strokeWidth={isActive ? 2.5 : 1.75}
                className={isActive ? 'text-primary' : 'text-3'}
                fill="none"
              />

              <span
                className={`label-m ${isActive ? 'text-primary' : 'text-3'}`}
              >
                {label}
              </span>
            </button>
          );
        })}
      </div>
    </nav>
  );
};

export default Footer;
