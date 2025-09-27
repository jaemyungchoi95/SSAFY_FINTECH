FROM node:20 AS build
WORKDIR /app

# 캐시 최적화
COPY package.json package-lock.json ./

RUN npm ci

COPY .env .
COPY . .
RUN npm run build

FROM nginx:stable-alpine
COPY --from=build /app/dist /usr/share/nginx/html
RUN rm /etc/nginx/conf.d/default.conf
COPY nginx/nginx.conf /etc/nginx/conf.d
EXPOSE 80
CMD ["nginx", "-g", "daemon off;"]
