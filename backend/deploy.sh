#!/bin/bash

# GiftHub 빠른 배포 스크립트 (로그 확인 없음)
# 사용법: ./quick-deploy.sh

echo "⚡ GiftHub 빠른 배포를 시작합니다..."

# 색상 코드
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# 에러 발생시 중단
set -e

echo -e "${YELLOW}🔄 배포 중...${NC}"
docker-compose down
docker-compose up --build -d

echo -e "${GREEN}✅ 배포 완료!${NC}"
echo -e "${GREEN}📊 컨테이너 상태:${NC}"
docker-compose ps

echo ""
echo -e "${GREEN}🌟 GiftHub가 성공적으로 배포되었습니다!${NC}"
echo "로그 확인: docker logs -f gifthub-spring"