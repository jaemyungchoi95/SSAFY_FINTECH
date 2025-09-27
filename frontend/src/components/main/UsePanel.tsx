/** 내부 하단 패널 (Bottom Sheet) */
const UsePanel: React.FC<{
  open: boolean;
  onClose: () => void;
  onUse: () => void;
}> = ({ open, onClose, onUse }) => {
  return (
    <div
      className={`fixed inset-x-0 bottom-0 z-50 transition-transform duration-300 ${
        open ? 'translate-y-0' : 'translate-y-full'
      }`}
    >
      {/* Dimmer */}
      <div
        onClick={onClose}
        className={`fixed inset-0 -z-10 bg-black/40 transition-opacity ${
          open ? 'opacity-100' : 'opacity-0 pointer-events-none'
        }`}
      />
      <div className="mx-auto w-full max-w-[480px] rounded-t-2xl bg-white p-4 shadow-xl">
        <div className="mx-auto mb-3 h-1.5 w-10 rounded-full bg-gray-300" />
        <div className="mb-3 text-center text-[15px] font-semibold">
          사용 처리하시겠어요?
        </div>
        <div className="flex justify-center gap-3">
          <button
            onClick={onClose}
            className="rounded-lg border border-gray-300 px-5 py-2 text-[14px]"
          >
            취소
          </button>
          <button
            onClick={onUse}
            className="rounded-lg bg-emerald-600 px-5 py-2 text-[14px] text-white"
          >
            사용완료 체크
          </button>
        </div>
      </div>
    </div>
  );
};

export default UsePanel;
