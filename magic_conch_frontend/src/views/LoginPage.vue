<template>
  <div class="login-page">
    <div class="background">
      <div class="glow"></div>
    </div>
    <div class="bubbles">
      <div class="bubble" v-for="n in 15" :key="n"></div>
    </div>
    <div class="content">
      <div class="center-content">
        <h1>基于提示词学习的大模型解题</h1>
        <p>- 毕业设计 -</p>

        <!-- 登录表单 -->
        <div v-if="showLoginForm">
          <input v-model="loginForm.username" type="text" placeholder="用户名" class="input-field" />
          <input v-model="loginForm.password" type="password" placeholder="密码" class="input-field" />
          <button @click="login" class="magic-button">登录</button>
        </div>

        <!-- 注册表单 -->
        <div v-if="showRegisterForm">
          <input v-model="registerForm.username" type="text" placeholder="用户名" class="input-field" />
          <input v-model="registerForm.password" type="password" placeholder="密码" class="input-field" />
          <input v-model="registerForm.email" type="email" placeholder="邮箱" class="input-field" />
          <button @click="register" class="magic-button">注册</button>
        </div>

        <button @click="toggleForm" class="magic-button toggle-button">切换到{{ showLoginForm ? '注册' : '登录' }}</button>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import axios from 'axios';
import { useRouter } from 'vue-router';

const showLoginForm = ref(true);
const showRegisterForm = ref(false);

const loginForm = ref({
  username: '',
  password: ''
});

const registerForm = ref({
  username: '',
  password: '',
  email: ''
});

const errors = ref({
  login: { username: '', password: '' },
  register: { username: '', password: '', email: '' }
});

// 切换登录/注册表单
const toggleForm = () => {
  showLoginForm.value = !showLoginForm.value;
  showRegisterForm.value = !showRegisterForm.value;
};


import { ElMessage } from 'element-plus'

const login = async () => {
  errors.value.login = { username: '', password: '' }
  if (!validateForm('login')) return
  
  try {
    const response = await axios.post('http://localhost:8080/api/user/login', loginForm.value, {
      headers: { 'Content-Type': 'application/json' }

    })
    console.log('后端返回数据:', response.data);

    if(response.data) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('userInfo', JSON.stringify({ role: response.data.role }));
      axios.defaults.headers.common['Authorization'] = `Bearer ${response.data.token}`;


ElMessage.success('登录成功');
      localStorage.setItem('token', response.data.token);
      router.push('/main');
    } else {
      ElMessage.error(response.data.message);
    }
  } catch (error) {
    ElMessage.error(`登录失败：${error.message}`)
  }
}

// 移除旧的Promise兼容写法
// 注册请求
const validateForm = (formType) => {
  let isValid = true;
  const emailRegex = /^[\w-]+(\.[\w-]+)*@([\w-]+\.)+[a-zA-Z]{2,7}$/;
  
  if(formType === 'register') {
    if(!registerForm.value.username) {
      errors.value.register.username = '用户名不能为空';
      isValid = false;
    }
    if(registerForm.value.password.length < 6) {
      errors.value.register.password = '密码至少6位';
      isValid = false;
    }
    if(!emailRegex.test(registerForm.value.email)) {
      errors.value.register.email = '邮箱格式不正确';
      isValid = false;
    }
  } else {
    if(!loginForm.value.username) {
      errors.value.login.username = '用户名不能为空';
      isValid = false;
    }
    if(!loginForm.value.password) {
      errors.value.login.password = '密码不能为空';
      isValid = false;
    }
  }
  return isValid;
};

const register = async () => {
  errors.value.register = { username: '', password: '', email: '' };
  if(!validateForm('register')) return;
  
  try {
    const response = await axios.post('http://localhost:8080/api/user/register', {
      username: registerForm.value.username,
      password: registerForm.value.password,
      email: registerForm.value.email
    });
    
    if(response.data) {
      localStorage.setItem('token', response.data.token);
      localStorage.setItem('userInfo', JSON.stringify({ role: response.data.role }));
      axios.defaults.headers.common['Authorization'] = `Bearer ${response.data.token}`;
// 由于找不到 ElMessage，若使用 Element Plus，需先导入 ElMessage
// 由于导入声明需在顶层，原导入位置不符合要求，故将此导入移至文件顶部的导入区域
// 此处应删除该导入，在文件顶部 <script setup lang="ts"> 标签内的其他导入处添加此导入
ElMessage.success('注册成功');
      toggleForm();
    } else {
      ElMessage.error(response.data.message);
    }
  } catch (error) {
    ElMessage.error('请求失败：' + error.response?.data?.message || error.message);
  }
};

const router = useRouter();

const goToMainPage = () => {
  router.push('/main');
};
</script>

<style scoped>
.login-page {
  position: relative;
  height: 100vh;
  overflow: hidden;
  background: url('@/assets/images/backGround.jpg') no-repeat center center;
  background-size: cover;
}

.background {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
  background: rgba(10, 25, 47, 0.7);
}

.glow {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(
    ellipse at center,
    rgba(29, 78, 216, 0.15) 0%,
    transparent 70%
  );
  filter: blur(60px);
  opacity: 0.8;
  animation: pulse 10s ease-in-out infinite alternate;
}

@keyframes pulse {
  0%, 100% {
    opacity: 0.5;
  }
  50% {
    opacity: 1;
  }
}

.content {
  position: relative;
  display: flex;
  height: 100%;
  z-index: 1;
  justify-content: center;
  align-items: center;
}

.center-content {
  text-align: center;
  color: white;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

h1 {
  font-size: 4em;
  margin-bottom: 20px;
  letter-spacing: 2px;
  text-shadow: 0 0 10px rgba(65, 184, 255, 0.7);
  animation: glow 3s ease-in-out infinite alternate;
}

@keyframes glow {
  from {
    text-shadow: 0 0 10px rgba(65, 184, 255, 0.7);
  }
  to {
    text-shadow: 0 0 20px rgba(65, 184, 255, 0.9), 0 0 30px rgba(65, 184, 255, 0.7);
  }
}

p {
  font-size: 1.4em;
  text-align: center;
  color: rgba(255, 255, 255, 0.8);
  text-shadow: 0 0 5px rgba(65, 184, 255, 0.5);
  margin: 0;
}

.input-field {
  margin: 10px;
  padding: 12px;
  border-radius: 10px;
  border: none;
  font-size: 1.2em;
  background-color: rgba(255, 255, 255, 0.8);
}

.magic-button {
  margin-top: 20px;
  padding: 15px 30px;
  font-size: 1.2em;
  color: #fff;
  background: linear-gradient(90deg, #00d2ff, #3a7bd5, #00d2ff);
  background-size: 200% 100%;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 0 15px rgba(0, 210, 255, 0.3);
}

.magic-button::before {
  content: '';
  position: absolute;
  top: -2px;
  left: -2px;
  right: -2px;
  bottom: -2px;
  background: linear-gradient(45deg, #00d2ff, #3a7bd5, #2ecc71, #00d2ff);
  background-size: 400% 400%;
  z-index: -1;
  animation: glowing 3s ease-in-out infinite;
  border-radius: 25px;
  opacity: 0;
  transition: opacity 0.3s ease;
}

.magic-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 0 20px rgba(0, 210, 255, 0.5);
}

.magic-button:hover::before {
  opacity: 1;
}

.magic-button:hover {
  background-position: 100% 0;
}

.magic-button:active {
  transform: translateY(1px);
}

@keyframes glowing {
  0% {
    background-position: 0 0;
  }
  50% {
    background-position: 400% 0;
  }
  100% {
    background-position: 0 0;
  }
}

.toggle-button {
  margin-top: 20px;
  padding: 10px 20px;
  font-size: 1.2em;
  color: #fff;
  background: linear-gradient(90deg, #ff7e5f, #feb47b);
  background-size: 200% 100%;
  border: none;
  border-radius: 25px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.toggle-button:hover {
  background-position: 100% 0;
}

.bubbles {
  position: absolute;
  width: 100%;
  height: 100%;
  z-index: 0;
  overflow: hidden;
  top: 0;
  left: 0;
}

.bubble {
  position: absolute;
  bottom: -100px;
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  opacity: 0.5;
  animation: rise 10s infinite ease-in;
}

@keyframes rise {
  0% {
    bottom: -100px;
    transform: translateX(0);
  }
  50% {
    transform: translate(100px, -500px);
  }
  100% {
    bottom: 1080px;
    transform: translateX(-200px);
  }
}
</style>
