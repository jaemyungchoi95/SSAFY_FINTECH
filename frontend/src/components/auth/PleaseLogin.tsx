import Button from '@/components/common/Button';
import React from 'react';

type Props = {
  title?: React.ReactNode;
  message?: string;
  cta?: string;
  onConfirm?: () => void; // 기본은 로그인 이동
};

const PleaseLogin: React.FC<Props> = ({
  title,
  message = '계속하려면 로그인해 주세요.',
  cta = '로그인하기',
  onConfirm,
}) => {
  const goLogin = () => window.location.assign('/oauth2/authorization/ssafy');

  return (
    <div className="p-6 flex flex-col items-center text-center gap-3">
      <h2 className="text-lg font-semibold">{title}</h2>
      <p className="text-sm text-gray-600">{message}</p>

      <div className="mt-3 flex gap-2">
        <Button variant="primary" size="m" onClick={onConfirm ?? goLogin}>
          {cta}
        </Button>

        <Button variant="tertiary" size="m" onClick={() => window.location.href = '/main'}>
            계속 둘러보기
        </Button>
        
      </div>
    </div>
  );
};

export default PleaseLogin;
