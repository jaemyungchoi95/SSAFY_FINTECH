import React, { useRef, useState, useEffect } from 'react';
import { Dialog, DialogContent, DialogHeader, DialogTitle } from '../ui/dialog';
import { ImagePlus } from 'lucide-react';
// 로컬환경 저장 데이터를 통한 이미지 로딩
import { saveImage, getImageBlob, promoteImageToGifticon } from '@/lib/db'; // 2) IndexedDB 헬퍼
import { uploadGifticon } from '@/api/wallet';
import Button from '../common/Button';

type Props = {
  open: boolean;
  onOpenChange: (v: boolean) => void;
  onSuccess?: () => void; // 부모(보관함)에서 카운트/목록 새로고침
  initialBlob?: Blob | null;
  initialText?: string;
};

const WalletRegistModal: React.FC<Props> = ({
  open,
  onOpenChange,
  onSuccess,
  initialBlob,
  initialText,
}) => {
  const fileRef = useRef<HTMLInputElement>(null);

  const [previewUrl, setPreviewUrl] = useState<string | null>(null);
  const [imageId, setImageId] = useState<string | null>(null);

  // 폼 값 (OCR 결과를 기본값으로 채움)
  const [brand, setBrand] = useState('');
  const [title, setTitle] = useState('');
  const [barcode, setBarcode] = useState('');
  const [expires, setExpires] = useState(''); // yyyy-mm-dd

  const [submitting, setSubmitting] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  useEffect(() => {
    if (!open) return;
    (async () => {
      if (initialBlob && !previewUrl) {
        // 1) 미리보기
        setPreviewUrl(URL.createObjectURL(initialBlob));

        // 2) IndexedDB 저장 (saveImage가 File을 기대하면 File로 래핑)
        const fileLike = new File([initialBlob], 'shared.jpg', {
          type: initialBlob.type || 'image/jpeg',
        });
        const id = await saveImage(fileLike);
        setImageId(id);

        // 3) 빠른 1차 파싱 (텍스트 힌트)
        if (initialText) {
          try {
            const code = initialText.match(/[A-Z0-9]{10,}/)?.[0] ?? '';
            const expiry =
              initialText.match(/(\d{4}[./-]\d{1,2}[./-]\d{1,2})/)?.[1] ?? '';
            if (code && !barcode) setBarcode(code);
            if (expiry && !expires) setExpires(expiry.replace(/[.]/g, '-'));
          } catch {}
        }

        // 4) OCR 보강 (선택)
        try {
          const text = await ocrBlob(initialBlob);
          if (text) {
            const p = parseOCR(text);
            setBrand((v) => v || p.brand);
            setTitle((v) => v || p.productName);
            setBarcode((v) => v || p.barcode);
            setExpires((v) => v || p.expires);
          }
        } catch {}
      }
    })();
  }, [open, initialBlob, initialText, previewUrl, barcode, expires]);

  const pickImage = () => fileRef.current?.click();

  const onFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    setPreviewUrl(URL.createObjectURL(file));
    const id = await saveImage(file); // IndexedDB에 저장(“로컬 보관” 모드도 대비)
    setImageId(id);

    try {
      const text = await ocrBlob(file); // 프론트 OCR(선택)
      if (text) {
        const p = parseOCR(text);
        setBrand((v) => v || p.brand);
        setTitle((v) => v || p.productName);
        setBarcode((v) => v || p.barcode);
        setExpires((v) => v || p.expires);
      }
    } catch (_) {
      /* OCR 실패해도 무시(수동입력 가능) */
    }
  };

  const onSubmit = async () => {
    setErrorMsg(null);
    if (!imageId) {
      setErrorMsg('이미지를 먼저 선택해 주세요.');
      return;
    }
    const blob = await getImageBlob(imageId);
    if (!blob) {
      setErrorMsg('이미지를 불러오지 못했습니다. 다시 선택해 주세요.');
      return;
    }

    setSubmitting(true);
    try {
      // 1) 서버 업로드 → gifticon_id 획득
      const newId = await uploadGifticon(blob);

      // 2) 로컬 IndexedDB: 임시키 → orig:${gifticonId} 로 승격
      await promoteImageToGifticon(imageId, newId);
      console.log('[IDB] promoted to', `orig:${newId}`);

      // 3) 종료/리프레시
      onOpenChange(false);
      onSuccess?.();
    } catch (e: any) {
      setErrorMsg(e?.message ?? '등록에 실패했습니다. 다시 시도해 주세요.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="radius-l bg-[var(--bg-1)] text-1 border border-[var(--divider-1)] p-0 pt-2 pb-6 w-[360px]">
        <DialogHeader>
          <DialogTitle className="flex justify-center label-l text-1 my-4">
            기프티콘 등록하기
          </DialogTitle>
        </DialogHeader>

        {/* 이미지 업로드 */}
        <div
          role="button"
          onClick={pickImage}
          className="w-full flex items-center justify-center cursor-pointer"
        >
          {previewUrl ? (
            <img
              src={previewUrl}
              alt="preview"
              className="w-[280px] max-h-[320px] object-contain"
            />
          ) : (
            <div className="flex flex-col items-center justify-center py-20 gap-s text-3">
              <ImagePlus size={40} />
              <p className="body-2">이미지 불러오기</p>
            </div>
          )}
          <input
            ref={fileRef}
            type="file"
            accept="image/*"
            hidden
            onChange={onFileChange}
          />
        </div>

        {/* 입력 필드 */}
        <section className="flex flex-col gap-s px-l py-m">
          {errorMsg && <p className="body-2 text-red-500">{errorMsg}</p>}
          {/* 나중에 브랜드, 제목, 바코드, 유효기간 input 붙일 자리 */}
        </section>

        {/* 버튼 */}
        <div className="px-l pb-l justify-center items-center flex">
          <Button
            variant="primary"
            size="l"
            className="w-[300px]"
            disabled={submitting}
            onClick={onSubmit}
          >
            {submitting ? '등록 중…' : '등록하기'}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
};

export default WalletRegistModal;
