declare module '@zxing/browser' {
    export * from '@zxing/library';

    export class BrowserMultiFormatReader {
        constructor(...args: any[]);
        decodeFromImageUrl(url: string): Promise<{getText(): string}>;
    }
}