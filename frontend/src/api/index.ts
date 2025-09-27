import { spring } from './client';

type ApiRes<T> = { success: boolean; message: string; data: T };

//1. 테스트 핸들러
export const testCall = async (): Promise<string> => {
  const res = await spring.get<ApiRes<{ message: string }>>('/api/test');
  return res.data.data.message; // "api 호출 성공데이터 반환!"
};

//2. 파라미터가 있는 테스트 핸들러
import type { ParamItem } from '../mocks/data';
export const paramTestCall = async (id: number): Promise<string> => {
  const res = await spring.get<ApiRes<ParamItem>>(`/api/test/${id}`);
  return res.data.data.message;
};
