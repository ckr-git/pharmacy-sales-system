#!/bin/bash
# 连锁药店销售系统 - 冒烟测试脚本

BASE_URL="http://localhost:8080/api"

echo "=== 连锁药店销售系统冒烟测试 ==="
echo ""

# 测试用户注册
echo "1. 测试用户注册..."
REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/user/register" \
  -H "Content-Type: application/json" \
  -d '{"username":"smoke_test_user","password":"Test123456","nickname":"冒烟测试","phone":"13900139000"}')
REGISTER_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
if [ "$REGISTER_CODE" = "200" ]; then
  echo "✓ 用户注册成功"
else
  echo "✗ 用户注册失败 (HTTP $REGISTER_CODE)"
fi

# 测试用户登录
echo "2. 测试用户登录..."
LOGIN_RESPONSE=$(curl -s -X POST "$BASE_URL/user/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"smoke_test_user","password":"Test123456"}')
TOKEN=$(echo "$LOGIN_RESPONSE" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d.get('data',{}).get('token',''))" 2>/dev/null)
if [ -n "$TOKEN" ]; then
  echo "✓ 用户登录成功"
else
  echo "✗ 用户登录失败"
  exit 1
fi

# 测试获取用户信息
echo "3. 测试获取用户信息..."
USER_INFO=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/user/info" \
  -H "Authorization: Bearer $TOKEN")
USER_CODE=$(echo "$USER_INFO" | tail -n1)
if [ "$USER_CODE" = "200" ]; then
  echo "✓ 获取用户信息成功"
else
  echo "✗ 获取用户信息失败 (HTTP $USER_CODE)"
fi

# 测试药品列表
echo "4. 测试药品列表..."
MEDICINE_LIST=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/medicine/list?page=1&size=10")
MEDICINE_CODE=$(echo "$MEDICINE_LIST" | tail -n1)
if [ "$MEDICINE_CODE" = "200" ]; then
  echo "✓ 获取药品列表成功"
else
  echo "✗ 获取药品列表失败 (HTTP $MEDICINE_CODE)"
fi

# 测试添加购物车
echo "5. 测试添加购物车..."
CART_ADD=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/cart/add" \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"medicineId":1,"quantity":1}')
CART_CODE=$(echo "$CART_ADD" | tail -n1)
if [ "$CART_CODE" = "200" ]; then
  echo "✓ 添加购物车成功"
else
  echo "✗ 添加购物车失败 (HTTP $CART_CODE)"
fi

# 测试查看购物车
echo "6. 测试查看购物车..."
CART_LIST=$(curl -s -w "\n%{http_code}" -X GET "$BASE_URL/cart/list" \
  -H "Authorization: Bearer $TOKEN")
CART_LIST_CODE=$(echo "$CART_LIST" | tail -n1)
if [ "$CART_LIST_CODE" = "200" ]; then
  echo "✓ 查看购物车成功"
else
  echo "✗ 查看购物车失败 (HTTP $CART_LIST_CODE)"
fi

echo ""
echo "=== 冒烟测试完成 ==="
