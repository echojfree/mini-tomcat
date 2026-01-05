// Mini Tomcat 测试脚本

console.log('Mini Tomcat JavaScript 加载成功！');
console.log('欢迎使用 Mini Tomcat v1.0.0');

/**
 * 测试 GET 请求
 */
function testGet() {
    window.location.href = '/index.html';
}

/**
 * 测试查询参数解析
 */
function testParams() {
    const name = prompt('请输入您的名字:', 'Mini Tomcat');
    const age = prompt('请输入您的年龄:', '1');

    if (name && age) {
        // 跳转到带参数的页面（测试参数解析）
        window.location.href = '/test.html?name=' + encodeURIComponent(name) + '&age=' + encodeURIComponent(age);
    }
}

/**
 * 页面加载完成后执行
 */
document.addEventListener('DOMContentLoaded', function() {
    console.log('页面加载完成');

    // 显示当前 URL 参数（如果有）
    const params = new URLSearchParams(window.location.search);
    if (params.has('name') || params.has('age')) {
        console.log('检测到 URL 参数:');
        params.forEach((value, key) => {
            console.log(`  ${key} = ${value}`);
        });

        // 在页面上显示参数
        const infoBox = document.querySelector('.info-box');
        if (infoBox) {
            let paramInfo = '<h3>检测到 URL 参数：</h3><ul>';
            params.forEach((value, key) => {
                paramInfo += `<li><strong>${key}</strong>: ${value}</li>`;
            });
            paramInfo += '</ul>';
            infoBox.innerHTML += paramInfo;
        }
    }
});
