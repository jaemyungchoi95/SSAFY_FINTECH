import { create } from 'zustand';

type OverlayState = {
  walletRegistOpen: boolean;
  openWalletRegist: () => void;
  closeWalletRegist: () => void;
  setWalletRegistOpen: (v: boolean) => void;
};

export const useOverlayStore = create<OverlayState>((set) => ({
  walletRegistOpen: false,
  openWalletRegist: () => set({ walletRegistOpen: true }),
  closeWalletRegist: () => set({ walletRegistOpen: false }),
  setWalletRegistOpen: (v) => set({ walletRegistOpen: v }),
}));
