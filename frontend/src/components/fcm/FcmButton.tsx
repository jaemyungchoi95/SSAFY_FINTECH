import { useFcm } from "@/hooks/useFcm";

export default function FcmButton() {
  const { permission, token, lastPayload, requestPermission } = useFcm();

  return (
    <div className="p-4 space-y-2">
      <div>알림 권한: <b>{permission}</b></div>
      {permission !== "granted" && (
        <button onClick={requestPermission} className="px-3 py-1 border rounded">
          알림 권한 허용 & 토큰 발급
        </button>
      )}
      {token && (
        <>
          <div className="text-xs break-all">Token: {token}</div>
          <div className="text-xs text-gray-600">Firebase 콘솔에서 위 토큰으로 테스트 푸시 전송</div>
        </>
      )}
      {lastPayload && (
        <pre className="text-xs whitespace-pre-wrap border rounded p-2">
          {JSON.stringify(lastPayload, null, 2)}
        </pre>
      )}
    </div>
  );
}

