require('dotenv').config();
const express = require('express');
const mysql = require('mysql2/promise');
const app = express();
app.use(express.json());
// 数据库连接信息从环境变量读取，避免把账号密码写进版本库；
// 本地可在 server/.env（已被 .gitignore 忽略）或系统环境变量中配置。
const pool = mysql.createPool({
    host: process.env.DB_HOST || '127.0.0.1',
    port: Number(process.env.DB_PORT) || 3306,
    user: process.env.DB_USER || 'root',
    password: process.env.DB_PASSWORD || '',
    database: process.env.DB_NAME || 'android_kaohe'
});
app.get('/users',async (req,res) => {
    const [rows] = await pool .query('SELECT id,account,role FROM users');
    res.json(rows);
});
// 管理员新增账号：与用户自助注册分开，可指定角色
app.post('/users', async (req, res) => {
    const { account, password, role } = req.body;
    if (!account || !password) {
        return res.json({ success: false, message: '账号和密码不能为空' });
    }
    if (!/^[A-Za-z][A-Za-z0-9_]{2,15}$/.test(account)) {
        return res.json({ success: false, message: '账号需为3-16位，字母开头，只能含字母、数字、下划线' });
    }
    if (password.length < 6 || password.length > 32) {
        return res.json({ success: false, message: '密码长度需为6-32位' });
    }
    if (role !== 'admin' && role !== 'user') {
        return res.json({ success: false, message: '角色只能是 admin 或 user' });
    }
    const [exist] = await pool.query('SELECT id FROM users WHERE account = ?', [account]);
    if (exist.length > 0) {
        return res.json({ success: false, message: '该账号已存在' });
    }
    await pool.query('INSERT INTO users (account, password, role) VALUES (?,?,?)', [account, password, role]);
    res.json({ success: true, message: '账号新增成功' });
});
app.post('/register', async(req,res) => {
    const { account,password } = req.body;
    if(!account || !password) {
        return res.json({ success: false,message: '账号和密码不能为空'});
    }
    // 账号：3-16 位，字母开头，只能用字母/数字/下划线
    if(!/^[A-Za-z][A-Za-z0-9_]{2,15}$/.test(account)) {
        return res.json({ success: false, message: '账号需为3-16位，字母开头，只能含字母、数字、下划线'});
    }
    if(password.length < 6 || password.length > 32) {
        return res.json({ success: false, message: '密码长度需为6-32位'});
    }
    const [exist] = await pool.query('SELECT id FROM users WHERE account = ?',[account]);
    if(exist.length > 0) {
        return res.json({ success: false, message: '该账号已被注册'});  
    }
    await pool.query('INSERT INTO users (account, password) VALUES (?,?)',[account,password]);
    res.json({ success: true, message: '注册成功'});
});
app.post('/login', async (req, res) => {
  const { account, password } = req.body;
  if (!account || !password) {
    return res.json({ success: false, message: '账号和密码不能为空' });
  }
  // 先只按账号查，能区分"账号不存在"和"密码错误"
  const [rows] = await pool.query(
    'SELECT account, password, role FROM users WHERE account = ?',
    [account]
  );
  if (rows.length === 0) {
    return res.json({ success: false, message: '该账号不存在' });
  }
  if (rows[0].password !== password) {
    return res.json({ success: false, message: '密码错误' });
  }
  res.json({ success: true, account: rows[0].account, role: rows[0].role });
});
app.delete('/users/:id', async (req, res) => {
    const id = req.params.id;
    // :id 是地址里的占位符，/users/3 里的 3 就进到 req.params.id
    const [rows] = await pool.query('SELECT role FROM users WHERE id = ?', [id]);
    if (rows.length === 0) {
        return res.json({ success: false, message: '该账号不存在' });
    }
    if (rows[0].role === 'admin') {
        const [admins] = await pool.query("SELECT COUNT(*) AS total FROM users WHERE role = 'admin'");
        if (admins[0].total <= 1) {
            return res.json({ success: false, message: '至少保留一个管理员账号' });
        }
    }
    await pool.query('DELETE FROM users WHERE id = ?', [id]);
    res.json({ success: true, message: '删除成功' });
});
app.put('/users/:id/password', async (req, res) => {
    const id = req.params.id;
    const { password } = req.body;
    if (!password) {
        return res.json({ success: false, message: '密码不能为空' });
    }
    if (password.length < 6 || password.length > 32) {
        return res.json({ success: false, message: '密码长度需为6-32位' });
    }
    const [rows] = await pool.query('SELECT id FROM users WHERE id = ?', [id]);
    if (rows.length === 0) {
        return res.json({ success: false, message: '该账号不存在' });
    }
    await pool.query('UPDATE users SET password = ? WHERE id = ?', [password, id]);
    res.json({ success: true, message: '密码修改成功' });
});

app.listen(3000,() => console.log('服务已启动'));
