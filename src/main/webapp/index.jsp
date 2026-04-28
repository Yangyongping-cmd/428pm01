<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<html>
<head>
    <title>食堂管理系统</title>
    <style>
        body {
            font-family: 'Microsoft YaHei', Arial, sans-serif;
            margin: 0;
            padding: 0;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            display: flex;
            justify-content: center;
            align-items: center;
        }
        .container {
            text-align: center;
            color: white;
        }
        h1 {
            font-size: 3em;
            margin-bottom: 20px;
            text-shadow: 2px 2px 4px rgba(0,0,0,0.3);
        }
        p {
            font-size: 1.2em;
            margin-bottom: 30px;
            opacity: 0.9;
        }
        .features {
            display: flex;
            flex-wrap: wrap;
            justify-content: center;
            gap: 20px;
            margin: 30px 0;
        }
        .feature {
            background: rgba(255,255,255,0.1);
            border-radius: 10px;
            padding: 20px;
            width: 150px;
            backdrop-filter: blur(10px);
            border: 1px solid rgba(255,255,255,0.2);
        }
        .feature h3 {
            margin: 0 0 10px 0;
            font-size: 1em;
        }
        .feature p {
            margin: 0;
            font-size: 0.9em;
            opacity: 0.8;
        }
        .btn {
            display: inline-block;
            background: white;
            color: #667eea;
            padding: 15px 30px;
            border-radius: 50px;
            text-decoration: none;
            font-weight: bold;
            margin-top: 20px;
            transition: all 0.3s ease;
        }
        .btn:hover {
            transform: translateY(-2px);
            box-shadow: 0 10px 20px rgba(0,0,0,0.2);
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>食堂管理系统</h1>
        <p>实现"采购-库存-菜品-就餐-结算-统计"全流程数字化管理</p>
        
        <div class="features">
            <div class="feature">
                <h3>基础设置</h3>
                <p>用户管理、权限控制、食堂信息</p>
            </div>
            <div class="feature">
                <h3>采购管理</h3>
                <p>供应商、采购订单、采购入库</p>
            </div>
            <div class="feature">
                <h3>库存管理</h3>
                <p>库存查询、预警、盘点</p>
            </div>
            <div class="feature">
                <h3>菜品管理</h3>
                <p>分类、信息、菜谱管理</p>
            </div>
            <div class="feature">
                <h3>就餐结算</h3>
                <p>饭卡、订餐、结算管理</p>
            </div>
            <div class="feature">
                <h3>数据统计</h3>
                <p>销售、库存、采购分析</p>
            </div>
        </div>
        
        <a href="api/login" class="btn">进入系统</a>
    </div>
</body>
</html>
