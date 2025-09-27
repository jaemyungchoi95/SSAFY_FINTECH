import React, { useRef, useState, useEffect } from 'react';
import { ChevronDown } from 'lucide-react';

type Props = {
  defaultOpen?: boolean; // 처음 렌더링 시 열림 여부
  renderSummary?: (open: boolean) => React.ReactNode;
  children: React.ReactNode; // 상세 내용
  className?: string;
};

const Accordion: React.FC<Props> = ({
  defaultOpen = false,
  renderSummary,
  children,
  className,
}) => {
  const [open, setOpen] = useState(defaultOpen);
  const panelRef = useRef<HTMLDivElement>(null);
  const [maxH, setMaxH] = useState<number | undefined>(undefined);

  // open 변경 시 콘텐츠 높이 측정해서 열고 닫음
  // → 닫힐 때는 0, 열릴 때는 실제 콘텐츠 높이(px)로 설정
  useEffect(() => {
    if (!open) {
      setMaxH(0);
      return;
    }
    if (!panelRef.current) return;
    setMaxH(panelRef.current.scrollHeight);
  }, [open, children]);

  return (
    <section
      className={`radius-l border border-[var(--divider-1)] bg-[var(--bg-1)] ${className ?? ''}`}
    >
      {/* 헤더 */}
      <button
        type="button"
        aria-expanded={open}
        onClick={() => setOpen((v) => !v)}
        className="flex w-full items-center justify-between px-4 py-3"
      >
        <span className="text-1 label-l">시세보기</span>

        {/* 접힘 상태일 때: 헤더 옆 */}
        {!open && renderSummary && (
          <div className="pl-26 text-[14px] text-[var(--text-3)]  overflow-hidden">
            {renderSummary(false)}
          </div>
        )}

        <ChevronDown
          size={20}
          strokeWidth={2}
          className={`ml-2 text-[var(--text-2)] opacity-70 transition-transform ${open ? 'rotate-180' : ''}`}
        />
      </button>

      {/* 펼침 상태일 때: 헤더 밑 */}
      {open && renderSummary && (
        <div className="px-4 pb-2">{renderSummary(true)}</div>
      )}

      {/* 패널 */}
      <div
        style={{ maxHeight: maxH, transition: 'max-height 280ms ease' }}
        className="overflow-hidden"
      >
        {/* scrollHeight 측정을 위해 ref 연결 */}
        {open && (
          <div ref={panelRef} className="px-4 pb-4">
            {children}
          </div>
        )}
      </div>
    </section>
  );
};

export default Accordion;
