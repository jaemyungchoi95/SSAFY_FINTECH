// src/api/alert.ts
import { spring } from './client';

type ServerEnvelope<T> = { status: string; message: string; data: T };
type ApiRes<T> = { status: string; message: string; data: T };

// ★ 서버는 snake/camel 섞여 올 수 있으니 전부 optional + union으로 받고, 아래서 정규화
type ServerNotificationRaw = {
  id: number;
  title?: string;

  type?: string;               // "FORK_CREATED" | "fork_created" ...
  isRead?: boolean | number;   // 1 | 0 | true | false
  is_read?: boolean | number;

  createdAt?: string;
  created_at?: string;

  postId?: number | null;
  post_id?: number | null;

  forkId?: number | null;
  fork_id?: number | null;

  price?: number | null;            // 등록가
  post_price?: number | null;       // 혹시 이렇게 올 수도 있어서
  offeredPrice?: number | null;     // 제안가
  offered_price?: number | null;

  recipient_user_id?: number | null; 
  recipientUserId?: number | null; 

  menu_image_url?: string | null; // 메뉴 이미지
  menuImageUrl?: string | null; // 메뉴 이미지

  role?: 'SELLER' | 'BUYER' | string; // 선택: 판매자/구매자 구분이 오면 사용
};

type PagedNotificationsRaw = {
  cursor: string | null;
  limit: number;
  notifications: ServerNotificationRaw[];
};

// 내부 표준 모델
export type ServerNotification = {
  id: number;
  title: string;
  type: string;            // UPPER_SNAKE
  isRead: boolean;
  createdAt: string;
  postId: number | null;
  forkId: number | null;
  price: number | null;        // 등록가
  offeredPrice: number | null; // 제안가
  recipientUserId: number | null; // 알림 대상자 아이디
  menuImageUrl: string | null; // 메뉴 이미지
  role?: 'SELLER' | 'BUYER';
};

function up(v?: string | null) {
  return String(v ?? '').trim().toUpperCase();
}
function toBool(v: any) {
  if (v === true || v === false) return v;
  if (v === 1 || v === '1' || v === 'true' || v === 'TRUE') return true;
  if (v === 0 || v === '0' || v === 'false' || v === 'FALSE') return false;
  return Boolean(v);
}

function normalize(n: ServerNotificationRaw): ServerNotification {
  const title = (n.title ?? '').trim();
  const type = up(n.type ?? (n as any).notificationType);
  const isRead = toBool(n.isRead ?? n.is_read);
  const createdAt = (n.createdAt ?? n.created_at ?? '').toString();

  const postId = (n.postId ?? n.post_id ?? null) as number | null;
  const forkId = (n.forkId ?? n.fork_id ?? null) as number | null;

  const price = (n.price ?? n.post_price ?? null) as number | null;
  const offeredPrice = (n.offeredPrice ?? n.offered_price ?? null) as number | null;

  const recipientUserId = (n.recipientUserId ?? n.recipient_user_id ?? null) as number | null;
  const menuImageUrl = (n.menuImageUrl ?? n.menu_image_url ?? null) as string | null;

  // 서버가 role을 주면 보존(없으면 undefined)
  const roleRaw = typeof n.role === 'string' ? up(n.role) : undefined;
  const role = roleRaw === 'SELLER' || roleRaw === 'BUYER' ? (roleRaw as 'SELLER' | 'BUYER') : undefined;

  return {
    id: n.id,
    title,
    type,
    isRead,
    createdAt,
    postId,
    forkId,
    price,
    offeredPrice,
    recipientUserId,
    menuImageUrl,
    role, // ★ 반드시 포함
  };
}


// ---- UI 모델 ----
export type Alert =
  | {
      kind: 'expiry';
      daysLeft: number;
      productName?: string;
      id: number;
      isRead: boolean;
      createdAt: string;
      // 추가: 식별용
      postId?: number | null;
      role?: 'SELLER' | 'BUYER';
      imageUrl?: string | null;
    }
  | {
      kind: 'deal';
      registPrice: number;
      dealPrice: number;
      productName?: string;
      id: number;
      isRead: boolean;
      createdAt: string;
      // 추가: 식별/분기용
      postId?: number | null;
      forkId?: number | null;
      role?: 'SELLER' | 'BUYER';
      onAccept?: () => void;
      onReject?: () => void;
      imageUrl?: string | null;
    }
  | {
      kind: 'status';
      status: 'completed' | 'rejected';
      productName?: string;
      id: number;
      isRead: boolean;
      createdAt: string;
      // 추가
      postId?: number | null;
      role?: 'SELLER' | 'BUYER';
      imageUrl?: string | null;
    };

  function inferRoleByType(t: string): 'SELLER' | 'BUYER' | undefined {
    switch (t) {
      case 'FORK_CREATED':    return 'SELLER'; // 제안 생성은 판매자만 수신
      case 'FORK_ACCEPTED':
      case 'FORK_REJECTED':   return 'BUYER'; // 수락/거절은 구매자만 수신
      case 'ORDER_COMPLETED':
      default:                return undefined;
    }
  }


  function mapToAlert(n: ServerNotification): Alert {
    // 타입 기반으로 1차 판별
    const role = inferRoleByType(n.type) ?? n.role; // (role 주입 전에는 undefined일 수 있음)

    switch (n.type) {
      case 'FORK_CREATED':
        return {
          kind: 'deal',
          registPrice: n.price ?? 0,
          dealPrice: n.offeredPrice ?? 0,
          productName: n.title || undefined,
          id: n.id,
          isRead: n.isRead,
          createdAt: n.createdAt,
          postId: n.postId ?? null,
          forkId: n.forkId ?? null,
          role: 'SELLER', // 고정
          imageUrl: n.menuImageUrl ?? null, 
          onAccept: n.forkId != null ? () => respondDeal(n.forkId!, 'accept') : undefined,
          onReject: n.forkId != null ? () => respondDeal(n.forkId!, 'reject') : undefined,
        };

      case 'FORK_ACCEPTED':
        // 구매자만 받음 → 항상 구매자 시점 문구
        return { 
          kind: 'status', 
          status: 'completed', 
          productName: n.title, 
          id: n.id, 
          isRead: n.isRead, 
          createdAt: n.createdAt, 
          postId: n.postId ?? null, 
          role: 'BUYER', 
          imageUrl: n.menuImageUrl ?? null, 
        };

      case 'FORK_REJECTED':
        // 구매자만 받음 → 항상 구매자 시점 문구
        return { 
          kind: 'status', 
          status: 'rejected', 
          productName: n.title, 
          id: n.id, 
          isRead: n.isRead, 
          createdAt: n.createdAt, 
          postId: n.postId ?? null, 
          role: 'BUYER', 
          imageUrl: n.menuImageUrl ?? null, 
      };

      case 'ORDER_COMPLETED':
        // 둘 다 받음 → role은 이후 AlertPage에서 resolveRoleByPost로 주입됨
        return { 
          kind: 'status', 
          status: 'completed', 
          productName: n.title, 
          id: n.id, 
          isRead: n.isRead, 
          createdAt: n.createdAt, 
          postId: n.postId ?? null, 
          role: role, 
          imageUrl: n.menuImageUrl ?? null
        };

      case 'GIFTICON_EXPIRE_SOON': {
        const m = (n.title || '').match(/(\d+)\s*일/i);
        const daysLeft = m ? Number(m[1]) : 0;
        return { 
          kind: 'expiry', 
          daysLeft, 
          productName: n.title, 
          id: n.id, 
          isRead: n.isRead, 
          createdAt: n.createdAt,
          postId: n.postId ?? null,
          role: undefined, 
          imageUrl: n.menuImageUrl ?? null,
        };
      }

      default:
        return { 
          kind: 'status', 
          status: 'completed', 
          productName: n.title, 
          id: n.id, 
          isRead: n.isRead, 
          createdAt: n.createdAt, 
          postId: n.postId ?? null, 
          role };
    }
  }

// ---- API ----
export async function fetchNotifications(params: {
  userId: number;
  cursor?: string | null;
  limit?: number;
}) {
  const { userId, cursor, limit = 10 } = params;
  const res = await spring.get<ServerEnvelope<PagedNotificationsRaw>>('/api/notifications', {
    params: { userId, limit, ...(cursor ? { cursor } : {}) },
  });
  if (res.data.status !== 'OK') throw new Error(res.data.message || 'fetchNotifications failed');
  
  const { notifications, cursor: nextCursor } = res.data.data;

  // 필터링 전부 제거 — 수신된 모든 알림을 그대로 표시
  const items = (notifications ?? [])
    .map(normalize)
    .map(n => mapToAlert(n))   // ← role 추론 포함
    .filter(Boolean) as Alert[];
  return { items, nextCursor, hasMore: nextCursor != null };
}

export async function fetchUnreadCount(userId: number): Promise<number> {
  const res = await spring.get<ServerEnvelope<{ unread: number }>>('/api/notifications/unread-count', { params: { userId } });
  if (res.data.status !== 'OK') throw new Error(res.data.message || 'fetchUnreadCount failed');
  return res.data.data.unread ?? 0;
}

export async function markNotificationRead(notificationId: number, userId: number): Promise<boolean> {
  const res = await spring.patch<ServerEnvelope<{}>>(`/api/notifications/${notificationId}/read`, null, { params: { userId } });
  if (res.data.status !== 'OK') throw new Error(res.data.message || 'markNotificationRead failed');
  return true;
}

export async function respondDeal(
  forkId: number,
  action: 'accept' | 'reject' | 'cancel' = 'accept',
): Promise<void> {
  const path =
    action === 'accept'
      ? `/api/payments/offers/${forkId}/approve`
      : action === 'reject'
      ? `/api/payments/offers/${forkId}/reject`
      : `/api/payments/offers/${forkId}/cancel`;

  const res = await spring.patch<ApiRes<{ status: string; message: string }>>(path);
  if (String(res.data.status).toUpperCase() !== 'OK') {
    throw new Error(res.data.message || `offer ${action} failed`);
  }
}
