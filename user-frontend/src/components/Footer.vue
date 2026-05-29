<template>
  <el-footer class="footer">
    <div class="footer-container">
      <!-- 版权信息区域 -->
      <div class="footer-info">
        <div class="footer-logo">
          <span class="text-2xl font-display font-bold">羽林<span class="text-neon-green">·Smash</span></span>
        </div>
        <p class="copyright">版权归属： 24计应中德二班曾俊福</p>
        <p class="copyright">学号：2401051011</p>
      </div>
      
      <!-- 快速链接区域 -->
      <div class="footer-links">
        <h3>快速链接</h3>
        <div class="link-grid">
          <a href="#" class="footer-link">关于我们</a>
          <a href="#" class="footer-link">联系方式</a>
          <a href="#" class="footer-link">隐私政策</a>
          <a href="#" class="footer-link">使用条款</a>
          <a href="#" class="footer-link">帮助中心</a>
        </div>
      </div>
      
      <!-- 诗句区域 -->
      <div class="footer-poetry">
        <pre class="poetry-content">云想衣裳花想容，一拍抽爆安赛龙。
独在异乡为异客，反手打烂陶菲克。
巴山楚水凄凉地，斜线突击石宇奇。
衣带渐宽终不悔，假放真推李宗伟。
山外青山楼外楼，滑铲接球骆建佑。
万水千山只等闲，拉吊突击秒桃田。
门前风景雨来佳，反手爆杀李梓嘉。</pre>
      </div>
    </div>
    
    <!-- 底部版权 -->
    <div class="footer-bottom">
      <p>&copy; 2024 羽林·Smash. ALL RIGHTS RESERVED.</p>
    </div>
  </el-footer>
</template>

<script setup>
</script>

<style lang="scss" scoped>
$neon-green: #ccff00;
$dark-bg: #0a0a0a;
$dark-surface: #1a1a1a;

.footer {
  background: #0a0a0a;
  color: #fff;
  padding: 50px 20px 30px;
  height: auto !important;
  border-top: 1px solid rgba(255, 255, 255, 0.05);

  .footer-container {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
    gap: 40px;
  }

  .footer-info {
    flex: 1;
    min-width: 250px;

    .footer-logo {
      margin-bottom: 16px;
      
      span {
        font-size: 1.5rem;
        font-weight: 700;
        letter-spacing: -0.02em;
      }
    }

    .copyright {
      margin: 0;
      font-size: 13px;
      color: #555;
      line-height: 1.8;
      font-weight: 400;
    }
  }

  .footer-links {
    flex: 1;
    min-width: 250px;

    h3 {
      font-size: 14px;
      font-weight: 600;
      color: #666;
      margin: 0 0 16px 0;
      text-transform: uppercase;
      letter-spacing: 0.1em;
    }

    .link-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(120px, 1fr));
      gap: 12px;
    }
    
    .footer-link {
      color: #555;
      font-size: 13px;
      text-decoration: none;
      transition: all 0.3s;
      
      &:hover {
        color: $neon-green;
        text-shadow: 0 0 8px rgba(204, 255, 0, 0.3);
      }
    }
  }

  .footer-poetry {
    flex: 1;
    min-width: 250px;

    .poetry-content {
      margin: 0;
      font-size: 12px;
      color: #444;
      line-height: 1.8;
      font-family: 'Inter', sans-serif;
      white-space: pre-wrap;
      word-break: break-word;
      font-style: italic;
    }
  }
  
  .footer-bottom {
    text-align: center;
    margin-top: 40px;
    padding-top: 20px;
    border-top: 1px solid rgba(255, 255, 255, 0.03);
    
    p {
      margin: 0;
      font-size: 11px;
      color: #333;
      text-transform: uppercase;
      letter-spacing: 0.15em;
    }
  }

  // 响应式设计
  @media (max-width: 768px) {
    padding: 30px 20px 20px;

    .footer-container {
      flex-direction: column;
      gap: 30px;
      text-align: center;
    }

    .footer-links {
      h3 {
        text-align: center;
      }

      .link-grid {
        grid-template-columns: repeat(2, 1fr);
        gap: 16px;
      }
    }
  }

  @media (max-width: 480px) {
    .footer-links {
      .link-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>