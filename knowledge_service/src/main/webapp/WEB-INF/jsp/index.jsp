<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>智能旅行助手 - 知识库管理</title>
    <style>
        :root {
            --bg: #f4f7fb;
            --card: #ffffff;
            --primary: #2563eb;
            --danger: #dc2626;
            --text: #1f2937;
            --muted: #6b7280;
            --border: #e5e7eb;
        }
        * { box-sizing: border-box; }
        body {
            margin: 0;
            font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
            background: linear-gradient(160deg, #eff6ff 0%, var(--bg) 45%);
            color: var(--text);
        }
        .wrap { max-width: 960px; margin: 0 auto; padding: 32px 20px 48px; }
        .header { display: flex; justify-content: space-between; align-items: center; gap: 16px; margin-bottom: 24px; }
        h1 { margin: 0; font-size: 1.75rem; }
        .sub { color: var(--muted); margin-top: 6px; font-size: 0.95rem; }
        .card {
            background: var(--card);
            border: 1px solid var(--border);
            border-radius: 14px;
            padding: 20px;
            box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
        }
        .actions { display: flex; gap: 10px; flex-wrap: wrap; }
        .btn {
            display: inline-block;
            padding: 10px 16px;
            border-radius: 10px;
            text-decoration: none;
            border: none;
            cursor: pointer;
            font-size: 0.95rem;
        }
        .btn-primary { background: var(--primary); color: #fff; }
        .btn-danger { background: var(--danger); color: #fff; }
        .btn-outline { background: #fff; color: var(--primary); border: 1px solid #bfdbfe; }
        .alert {
            padding: 12px 14px;
            border-radius: 10px;
            margin-bottom: 16px;
        }
        .alert-success { background: #ecfdf5; color: #065f46; border: 1px solid #a7f3d0; }
        .alert-error { background: #fef2f2; color: #991b1b; border: 1px solid #fecaca; }
        table { width: 100%; border-collapse: collapse; margin-top: 8px; }
        th, td { padding: 12px 10px; border-bottom: 1px solid var(--border); text-align: left; font-size: 0.92rem; }
        th { color: var(--muted); font-weight: 600; }
        .tag {
            display: inline-block;
            padding: 2px 8px;
            border-radius: 999px;
            font-size: 0.78rem;
        }
        .tag-user { background: #dbeafe; color: #1d4ed8; }
        .tag-builtin { background: #f3f4f6; color: #4b5563; }
        .inline-form { display: inline; }
        .path { margin-top: 14px; color: var(--muted); font-size: 0.85rem; word-break: break-all; }
        .empty { text-align: center; color: var(--muted); padding: 28px 0; }
    </style>
</head>
<body>
<div class="wrap">
    <div class="header">
        <div>
            <h1>知识库管理</h1>
            <p class="sub">上传 Markdown 攻略，持久化至 user_data，并同步至 Chroma 向量库</p>
        </div>
        <div class="actions">
            <a class="btn btn-primary" href="<c:url value='/upload'/>">上传攻略</a>
            <form class="inline-form" method="post" action="<c:url value='/rebuild'/>"
                  onsubmit="return confirm('确认执行全量向量重建？可能耗时较长。');">
                <button class="btn btn-outline" type="submit">全量重建</button>
            </form>
        </div>
    </div>

    <c:if test="${not empty successMessage}">
        <div class="alert alert-success">${successMessage}</div>
    </c:if>
    <c:if test="${not empty errorMessage}">
        <div class="alert alert-error">${errorMessage}</div>
    </c:if>

    <div class="card">
        <h2 style="margin-top:0;font-size:1.1rem;">攻略文件列表</h2>
        <c:choose>
            <c:when test="${empty files}">
                <p class="empty">暂无攻略文件，请先上传。</p>
            </c:when>
            <c:otherwise>
                <table>
                    <thead>
                    <tr>
                        <th>城市</th>
                        <th>文件名</th>
                        <th>类型</th>
                        <th>大小</th>
                        <th>更新时间</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="item" items="${files}">
                        <tr>
                            <td>${item.city}</td>
                            <td>${item.filename}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${item.userUploaded}">
                                        <span class="tag tag-user">用户上传</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="tag tag-builtin">内置数据</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${item.sizeBytes} B</td>
                            <td>${item.updatedAt}</td>
                            <td>
                                <c:if test="${item.userUploaded}">
                                    <form class="inline-form" method="post" action="<c:url value='/delete'/>"
                                          onsubmit="return confirm('确认删除「${item.city}」的攻略？');">
                                        <input type="hidden" name="city" value="${item.city}"/>
                                        <button class="btn btn-danger" type="submit" style="padding:6px 10px;font-size:0.85rem;">删除</button>
                                    </form>
                                </c:if>
                                <c:if test="${not item.userUploaded}">
                                    <span style="color:var(--muted);font-size:0.85rem;">只读</span>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
        <p class="path">用户数据目录：${userDataDir}</p>
    </div>
</div>
</body>
</html>
