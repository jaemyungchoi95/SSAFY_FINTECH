import { spring } from './client';

type ApiRes<T> = { success: boolean; message: string; data: T };
