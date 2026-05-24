<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1"/>
    <title>上传攻略 - 智能旅行助手知识库</title>
    <style>
        body {
            margin: 0;
            font-family: "Segoe UI", "PingFang SC", "Microsoft YaHei", sans-serif;
            background: #f4f7fb;
            color: #1f2937;
        }
        .wrap { max-width: 640px; margin: 0 auto; padding: 40px 20px; }
        .card {
            background: #fff;
            border: 1px solid #e5e7eb;
            border-radius: 14px;
            padding: 24px;
            box-shadow: 0 8px 24px rgba(15, 23, 42, 0.06);
        }
        h1 { margin-top: 0; font-size: 1.5rem; }
        label { display: block; margin: 14px 0 6px; font-weight: 600; }
        input[type="text"], input[type="file"] {
            width: 100%;
            padding: 10px 12px;
            border: 1px solid #d1d5db;
            border-radius: 10px;
            font-size: 1rem;
        }
        .hint { color: #6b7280; font-size: 0.88rem; margin-top: 4px; }
        .btn {
            margin-top: 20px;
            width: 100%;
            padding: 12px;
            border: none;
            border-radius: 10px;
            background: #2563eb;
            color: #fff;
            font-size: 1rem;
            cursor: pointer;
        }
        .back { display: inline-block; margin-bottom: 16px; color: #2563eb; text-decoration: none; }
        .alert-error {
            background: #fef2f2;
            color: #991b1b;
            border: 1px solid #fecaca;
            padding: 12px;
            border-radius: 10px;
            margin-bottom: 14px;
        }
        ul { padding-left: 20px; color: #4b5563; font-size: 0.9rem; }
    </style>
</head>
<body>
<div class="wrap">
    <a class="back" href="<c:url value='/'/>">← 返回列表</a>
    <div class="card">
        <h1>上传 Markdown 攻略</h1>

        <c:if test="${not empty errorMessage}">
            <div class="alert-error">${errorMessage}</div>
        </c:if>

        <form method="post" action="<c:url value='/upload'/>" enctype="multipart/form-data">
            <label for="city">城市名称</label>
            <input id="city" name="city" type="text" placeholder="例如：北京" required/>
            <p class="hint">支持常见城市自动映射；或上传 beijing_guide.md 这类标准命名文件。</p>

            <label for="file">攻略文件 (.md)</label>
            <input id="file" name="file" type="file" accept=".md,text/markdown" required/>

            <button class="btn" type="submit">上传并写入向量库</button>
        </form>

        <ul style="margin-top:20px;">
            <li>同一城市重复上传将先删后插（upsert）。</li>
            <li>文件持久化在 ai_service/user_data/，与内置 ai_service/data/ 分离。</li>
            <li>上传成功后会调用 Python 服务增量更新 Chroma。</li>
        </ul>
    </div>
</div>
</body>
</html>
