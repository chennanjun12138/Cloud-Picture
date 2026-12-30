-- 仅供本地 HTTP 联调使用的公开图片，不指向真实 COS 或业务用户。
INSERT INTO user (id, userAccount, userPassword, userName, userRole, isDelete)
VALUES (2001, 'http_test', 'not-used', 'HTTP测试作者', 'user', 0);

INSERT INTO picture
(id, url, name, userId, reviewStatus, isDelete, likeCount, favoriteCount, viewCount, downloadCount)
VALUES
(9001, 'https://example.com/http-test.webp', 'HTTP公开联调图片', 2001, 1, 0, 0, 0, 0, 0),
(9002, 'https://example.com/http-reviewing.webp', 'HTTP待审核图片', 2001, 0, 0, 0, 0, 0, 0);
