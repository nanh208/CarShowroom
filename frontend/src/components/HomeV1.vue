<template>
  <div class="v1-home">
    <!-- 1. SUBHEADER METADATA STRIP -->
    <div class="v1-meta-strip">
      <div class="v1-meta-inner">
        <span class="v1-meta-left">ARES SELECT / VOL. 01</span>
        <span class="v1-meta-center">RC &amp; COLLECTIBLE OBJECTS</span>
        <router-link to="/collections" class="v1-meta-right">Khám phá bộ sưu tập ↗</router-link>
      </div>
    </div>

    <!-- 2. MAIN FIRST FOLD: EDITORIAL TRIPTYCH MERCHANDISING -->
    <section class="v1-triptych" aria-label="Editorial Showcase">
      <div class="v1-triptych-inner">
        <!-- LEFT PANEL: DIE-CAST CLOSEUP -->
        <router-link :to="{ path: '/products', query: { type: 'MODEL,DISPLAY' } }" class="v1-panel v1-panel-left">
          <img src="/images/v1/hero-left-clean.jpg" alt="01 / DIE-CAST" class="v1-panel-img" />
          <div class="v1-panel-shade" />
          <div class="v1-panel-caption">
            <span class="v1-panel-kicker">01 / DIE-CAST</span>
            <h3 class="v1-panel-title">Tỉ lệ nhỏ. Giá trị lớn.</h3>
            <span class="v1-panel-link">Xem mô hình ↗</span>
          </div>
        </router-link>

        <!-- CENTER PANEL: STUDIO DRIFT COUPE -->
        <div class="v1-panel v1-panel-center">
          <img :src="heroSlides[slideIdx].image" :alt="heroSlides[slideIdx].name" class="v1-panel-img v1-center-img" />
          
          <div class="v1-center-header">
            <h2 class="v1-center-slogan">{{ heroSlides[slideIdx].headline }}</h2>
          </div>

          <!-- Floating product info strip anchored at bottom inside panel -->
          <div class="v1-product-strip">
            <div class="v1-strip-meta">
              <span class="v1-strip-name">{{ heroSlides[slideIdx].name }}</span>
              <span class="v1-strip-sub">{{ heroSlides[slideIdx].specs }}</span>
            </div>
            <div class="v1-strip-price">{{ vnd(heroSlides[slideIdx].price) }}</div>
            <router-link :to="heroSlides[slideIdx].link" class="v1-strip-btn">
              Khám phá xe ↗
            </router-link>
          </div>

          <!-- Slider Index 01 — 03 -->
          <div class="v1-slider-index">
            <button
              v-for="(s, idx) in heroSlides"
              :key="idx"
              :class="['v1-slide-dot', { on: idx === slideIdx }]"
              :aria-label="`Slide ${idx + 1}`"
              @click.stop="slideIdx = idx"
            >
              0{{ idx + 1 }}
            </button>
            <span class="v1-slide-sep">—</span>
            <span class="v1-slide-total">0{{ heroSlides.length }}</span>
          </div>
        </div>

        <!-- RIGHT PANEL: PERFORMANCE MACRO -->
        <router-link :to="{ path: '/products', query: { type: 'RC' } }" class="v1-panel v1-panel-right">
          <img src="/images/v1/hero-right-clean.jpg" alt="02 / PERFORMANCE" class="v1-panel-img" />
          <div class="v1-panel-shade" />
          <div class="v1-panel-caption">
            <span class="v1-panel-kicker">02 / PERFORMANCE</span>
            <h3 class="v1-panel-title">Bên trong mỗi chuyển động.</h3>
            <span class="v1-panel-link">Khám phá RC ↗</span>
          </div>
        </router-link>
      </div>
    </section>

    <!-- 3. SLIM CATEGORY NAVIGATION WITH UNDERSTATED MONOCHROME SILHOUETTES -->
    <nav class="v1-catnav" aria-label="Danh mục nổi bật">
      <div class="v1-catnav-inner" ref="catNavInnerRef">
        <!-- Nền chọn xám pha đỏ rất nhạt cùng gạch chân đỏ rượu trượt từ mục cũ sang mục mới -->
        <div
          class="v1-cat-indicator"
          :style="indicatorStyle"
          aria-hidden="true"
        >
          <div class="v1-cat-indicator-bg" />
          <div class="v1-cat-indicator-line" />
        </div>

        <router-link
          v-for="(cat, idx) in categories"
          :key="cat.num"
          :ref="el => setCatItemRef(el, idx)"
          :to="cat.to"
          :class="[
            'v1-cat-item',
            {
              'is-active': activeCatIndex === idx,
              'is-launch-right': activeCatIndex === idx && launchDir === 'right' && isLaunching,
              'is-launch-left': activeCatIndex === idx && launchDir === 'left' && isLaunching,
              'is-launching': activeCatIndex === idx && isLaunching
            }
          ]"
          :tabindex="0"
          @click="onCatSelect(idx, $event)"
          @focus="onCatFocus(idx)"
        >
          <span
            class="v1-cat-num"
            :key="`num-${idx}-${activeCatIndex === idx ? animKey : 0}`"
          >
            {{ cat.num }}
          </span>

          <div
            class="v1-cat-vehicle-box"
            :key="`veh-${idx}-${activeCatIndex === idx ? animKey : 0}`"
          >
            <span class="v1-cat-icon" v-html="cat.svg" />
            <!-- Vệt gạch mảnh lướt dưới xe rồi tan đi -->
            <span class="v1-cat-skid-line" aria-hidden="true" />
          </div>

          <span
            class="v1-cat-name"
            :key="`name-${idx}-${activeCatIndex === idx ? animKey : 0}`"
          >
            {{ cat.name }}
          </span>

          <!-- Đường phân cách cơ khí co nhẹ khi hover / focus -->
          <span
            v-if="idx < categories.length - 1"
            class="v1-cat-divider"
            aria-hidden="true"
          />
        </router-link>
      </div>
    </nav>

    <div class="v1-container">
      <!-- 4. LOWER HALF: MEANINGFUL BEAUTIFUL PRODUCT SHOPPING GRID -->
      <section class="v1-shop-section">
        <div class="v1-shop-header">
          <div class="v1-shop-title-wrap">
            <h2 class="v1-shop-title">ĐƯỢC GIỚI SƯU TẦM LỰA CHỌN</h2>
            <div class="v1-shop-filters">
              <button
                v-for="tab in filterTabs"
                :key="tab.key"
                :class="['v1-filter-tab', { active: activeFilter === tab.key }]"
                @click="activeFilter = tab.key"
              >
                {{ tab.label }}
              </button>
            </div>
          </div>
          <router-link to="/products" class="v1-shop-all">Xem tất cả ↗</router-link>
        </div>

        <!-- 4-COLUMN CONSISTENT PRODUCT GRID -->
        <div class="v1-product-grid">
          <div
            v-for="(prod, i) in filteredProducts"
            :key="prod.id || i"
            class="v1-card"
          >
            <!-- Top Tag & Wishlist -->
            <div class="v1-card-top">
              <span v-if="prod.tag" class="v1-card-tag">{{ prod.tag }}</span>
              <button
                type="button"
                :class="['v1-card-wish', { active: prefs.isWished(prod.id) }]"
                :title="prefs.isWished(prod.id) ? 'Bỏ yêu thích' : 'Yêu thích'"
                @click.stop="toggleWish(prod)"
              >
                <svg viewBox="0 0 24 24" width="18" height="18" :fill="prefs.isWished(prod.id) ? '#6e1c24' : 'none'" stroke="currentColor" stroke-width="1.8">
                  <path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"/>
                </svg>
              </button>
            </div>

            <!-- Vehicle Photo on Seamless Pale-Gray Background -->
            <router-link :to="`/products/${prod.id}`" class="v1-card-image-wrap">
              <img
                :ref="el => setCardImgRef(el, prod.id)"
                :src="prod.image"
                :alt="prod.name"
                class="v1-card-img"
                loading="lazy"
              />
            </router-link>

            <!-- Card Information Footer -->
            <div class="v1-card-body">
              <router-link :to="`/products/${prod.id}`" class="v1-card-name">{{ prod.name }}</router-link>
              <div class="v1-card-sub">{{ prod.scaleType }}</div>
              
              <div class="v1-card-rating">
                <span class="v1-stars">
                  <svg v-for="s in 5" :key="s" viewBox="0 0 24 24" width="12" height="12" fill="currentColor">
                    <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                  </svg>
                </span>
                <span class="v1-rate-text">{{ prod.rating }} ({{ prod.reviews }} đánh giá)</span>
              </div>

              <div class="v1-card-bottom-row">
                <div class="v1-card-price">{{ vnd(prod.price) }}</div>
                
                <div class="v1-card-actions">
                  <label class="v1-card-compare" title="So sánh mẫu xe này">
                    <input
                      type="checkbox"
                      :checked="prefs.inCompare(prod.id)"
                      @change="prefs.toggleCompare(prod)"
                    />
                    <span>So sánh</span>
                  </label>

                  <!-- Deep Oxblood Square Shopping Bag Button -->
                  <button
                    type="button"
                    class="v1-card-buy-btn"
                    :title="`Thêm ${prod.name} vào giỏ`"
                    @click.stop="addToCart(prod, $event)"
                  >
                    <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4H6z"/><line x1="3" y1="6" x2="21" y2="6"/><path d="M16 10a4 4 0 01-8 0"/>
                    </svg>
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- 5. BENTO EDITORIAL SPOTLIGHT: BỘ SƯU TẬP TUYỂN CHỌN -->
      <section class="v1-bento-section">
        <div class="v1-sub-header">
          <div>
            <span class="v1-eyebrow">EDITORIAL SPOTLIGHT</span>
            <h3 class="v1-section-title">BỘ SƯU TẬP &amp; PHIÊN BẢN ĐẶC SẮC</h3>
          </div>
          <router-link to="/collections" class="v1-view-more">Tất cả bộ sưu tập →</router-link>
        </div>

        <div class="v1-bento-grid">
          <!-- Bento Main: Kyosho Classic Supercars -->
          <router-link :to="{ path: '/products', query: { type: 'MODEL,DISPLAY', q: 'kyosho' } }" class="v1-bento-card v1-bento-main">
            <img src="/images/toys/kyosho-countach-0.jpg" alt="Kyosho Supercars" class="v1-bento-bg" />
            <div class="v1-bento-overlay" />
            <div class="v1-bento-content">
              <span class="v1-bento-tag">1:18 COLLECTIBLE</span>
              <h4>KYOSHO CLASSIC SUPERCARS SERIES</h4>
              <p>Tái hiện huyền thoại xe đua và các biểu tượng tốc độ thế kỷ 20 với độ chi tiết tinh xảo từng đinh tán vỏ xe và động cơ cơ khí.</p>
              <span class="v1-bento-btn">Khám phá bộ sưu tập ↗</span>
            </div>
          </router-link>

          <!-- Bento Top Right: Brushless & Tuning -->
          <router-link :to="{ path: '/products', query: { grp: 'ACCESSORY' } }" class="v1-bento-card v1-bento-sub">
            <img src="/images/toys/brushless-0.jpg" alt="Brushless Power" class="v1-bento-bg" />
            <div class="v1-bento-overlay" />
            <div class="v1-bento-content">
              <span class="v1-bento-tag">PERFORMANCE PARTS</span>
              <h4>BRUSHLESS 8S &amp; TUNING GEAR</h4>
              <p>Động cơ không chổi than, điều tốc ESC chống nước và bánh răng thép cường lực cho xe RC hiệu năng cao.</p>
              <span class="v1-bento-link">Xem linh kiện ↗</span>
            </div>
          </router-link>

          <!-- Bento Bottom Right: Limited Die-Cast Vault -->
          <router-link :to="{ path: '/products', query: { type: 'MODEL' } }" class="v1-bento-card v1-bento-sub">
            <img src="/images/toys/bburago-sf90-0.jpg" alt="Die-Cast Vault" class="v1-bento-bg" />
            <div class="v1-bento-overlay" />
            <div class="v1-bento-content">
              <span class="v1-bento-tag">PREMIUM DIE-CAST</span>
              <h4>LIMITED SERIALIZED VAULT</h4>
              <p>Mô hình đúc nguyên khối zamac đánh số serial giới hạn toàn cầu dành riêng cho người sưu tầm sành sỏi.</p>
              <span class="v1-bento-link">Xem phòng trưng bày ↗</span>
            </div>
          </router-link>
        </div>
      </section>

      <!-- 6. LIVE AUCTIONS: SÀN ĐẤU GIÁ HÀNG HIẾM -->
      <section v-if="auctions.length" class="v1-section">
        <div class="v1-sub-header">
          <div>
            <span class="v1-eyebrow">AUCTION HOUSE</span>
            <h3 class="v1-section-title">SÀN ĐẤU GIÁ HÀNG HIẾM &amp; PHIÊN BẢN ĐỘC BẢN</h3>
          </div>
          <router-link to="/auctions" class="v1-view-more">Tất cả phiên đấu giá →</router-link>
        </div>
        <div class="v1-auction-grid">
          <router-link v-for="a in auctions.slice(0, 3)" :key="a.id" :to="`/auctions/${a.id}`" class="v1-auction-card">
            <div class="v1-auc-img">
              <img :src="a.images?.[0]" :alt="a.title" loading="lazy" />
              <span :class="['v1-auc-badge', a.status]">{{ a.status === 'LIVE' ? '● Đang diễn ra' : 'Sắp mở sàn' }}</span>
            </div>
            <div class="v1-auc-info">
              <h4>{{ a.title }}</h4>
              <div class="v1-auc-row">
                <span class="v1-auc-label">Giá hiện tại:</span>
                <span class="v1-auc-val">{{ vnd(a.currentPrice) }}</span>
              </div>
              <div class="v1-auc-foot">
                <span class="v1-auc-timer">Thời gian còn lại: <b>{{ a.status === 'LIVE' ? 'Đang mở' : 'Sắp mở' }}</b></span>
                <span class="v1-auc-btn">Đặt giá ↗</span>
              </div>
            </div>
          </router-link>
        </div>
      </section>

      <!-- 7. FLASH SALE & COMBO ƯU ĐÃI -->
      <section v-if="flash.length" class="v1-section">
        <div class="v1-sub-header">
          <div>
            <span class="v1-eyebrow">LIMITED TIME OFFERS</span>
            <h3 class="v1-section-title">⚡ FLASH SALE ĐANG MỞ BÁN</h3>
          </div>
          <router-link to="/promotions" class="v1-view-more">Xem tất cả ưu đãi →</router-link>
        </div>
        <div class="v1-grid-4">
          <ProductCard v-for="x in flash.slice(0, 4)" :key="x.flash.id" :p="x.product" :flash="x.flash" />
        </div>
      </section>

      <!-- 8. ENGINEERING & CRAFTSMANSHIP MANIFESTO -->
      <section class="v1-manifesto-section">
        <div class="v1-manifesto-header">
          <span class="v1-eyebrow">DESIGN PHILOSOPHY &amp; ENGINEERING</span>
          <h3 class="v1-manifesto-title">TIÊU CHUẨN KỸ THUẬT &amp; TRIẾT LÝ SƯU TẦM ARES</h3>
        </div>
        <div class="v1-manifesto-grid">
          <div class="v1-manifesto-col">
            <span class="v1-manifesto-num">01</span>
            <h4>TỶ LỆ CHUẨN XÁC TUYỆT ĐỐI</h4>
            <p>Mỗi chi tiết từ bu-lông mâm xe, tem đua tampo-print đến kết cấu vi sai đều được đo đạc chính xác theo bản vẽ CAD nguyên mẫu từ các hãng xe danh tiếng.</p>
          </div>
          <div class="v1-manifesto-col">
            <span class="v1-manifesto-num">02</span>
            <h4>VẬT LIỆU CAO CẤP CHUYÊN DỤNG</h4>
            <p>Hợp kim kẽm đúc nguyên khối Zamac, sợi carbon dệt đa hướng, nhôm hàng không 7075 T6 và nhựa composite chịu va đập cực hạn trên mọi đường chạy RC.</p>
          </div>
          <div class="v1-manifesto-col">
            <span class="v1-manifesto-num">03</span>
            <h4>KIỂM ĐỊNH XUẤT XƯỞNG 3 LỚP</h4>
            <p>100% sản phẩm trước khi giao đến tay nhà sưu tập đều được kỹ thuật viên ARES cân chỉnh góc lái, kiểm tra vi sai và đóng gói niêm phong chống sốc 3 lớp.</p>
          </div>
        </div>
      </section>

      <!-- 9. REVIEWS & COMMUNITY VOICES -->
      <section class="v1-section">
        <div class="v1-sub-header">
          <div>
            <span class="v1-eyebrow">COLLECTOR VOICES</span>
            <h3 class="v1-section-title">ĐÁNH GIÁ TỪ CỘNG ĐỒNG SƯU TẦM</h3>
          </div>
        </div>
        <div class="v1-reviews-grid">
          <div v-for="r in displayReviews" :key="r.id" class="v1-review-card">
            <div class="v1-rev-stars">
              <span v-for="s in (r.rating || 5)" :key="s">★</span>
            </div>
            <p class="v1-rev-quote">“{{ r.comment }}”</p>
            <div class="v1-rev-author">
              <b>{{ r.author }}</b>
              <small>{{ r.role }}</small>
            </div>
          </div>
        </div>
      </section>
    </div>

    <!-- 10. VERY BOTTOM NARROW TRUST LINE -->
    <div class="v1-trust-bar">
      <div class="v1-trust-inner">
        <div class="v1-trust-item">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.6">
            <path d="M12 2L3 6v6c0 5.5 3.8 10.7 9 12 5.2-1.3 9-6.5 9-12V6l-9-4z"/><polyline points="9 12 11 14 15 10"/>
          </svg>
          <span>Chính hãng 100%</span>
        </div>
        <div class="v1-trust-sep" />
        <div class="v1-trust-item">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.6">
            <path d="M21.5 2v6h-6M2.5 22v-6h6"/><path d="M20 11.5A8.5 8.5 0 005.1 7.1L2.5 10M4 12.5A8.5 8.5 0 0018.9 16.9l2.6-2.9"/>
          </svg>
          <span>Đổi trả 7 ngày</span>
        </div>
        <div class="v1-trust-sep" />
        <div class="v1-trust-item">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.6">
            <path d="M14.7 6.3a4 4 0 00-5.4 5.4L3 18l3 3 6.3-6.3a4 4 0 005.4-5.4l-2.5 2.5-2.5-.5-.5-2.5 2.5-2.5z"/><path d="M18 3l3 3-2 2-3-3 2-2z"/>
          </svg>
          <span>Hỗ trợ kỹ thuật chuyên sâu</span>
        </div>
        <div class="v1-trust-sep" />
        <div class="v1-trust-item">
          <svg viewBox="0 0 24 24" width="20" height="20" fill="none" stroke="currentColor" stroke-width="1.6">
            <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/><polyline points="3.27 6.96 12 12.01 20.73 6.96"/><line x1="12" y1="22.08" x2="12" y2="12"/>
          </svg>
          <span>Đóng gói bảo vệ 3 lớp</span>
        </div>
      </div>
    </div>

    <!-- 11. VIP COLLECTOR CLUB NEWSLETTER -->
    <div class="v1-club-section">
      <div class="v1-club-inner">
        <div class="v1-club-content">
          <span class="v1-eyebrow">ARES COLLECTORS PRIVILEGE</span>
          <h3>GIA NHẬP HỘI VIÊN ARES COLLECTOR CLUB</h3>
          <p>Nhận thông báo sớm nhất về các đợt phát hành phiên bản giới hạn, lịch mở sàn đấu giá và quyền lợi voucher ưu đãi độc quyền.</p>
        </div>
        <form class="v1-club-form" @submit.prevent="onNewsletter">
          <input v-model="email" type="email" placeholder="Nhập địa chỉ email của bạn..." required />
          <button type="submit" class="v1-club-btn">Đăng ký nhận tin ↗</button>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick } from 'vue'
import { vnd } from '../format'
import { useCart } from '../stores/cart'
import { usePrefs, toast } from '../stores/prefs'
import { flyToCart } from '../motion'
import ProductCard from './ProductCard.vue'

const props = defineProps({
  products: { type: Array, default: () => [] },
  flash: { type: Array, default: () => [] },
  auctions: { type: Array, default: () => [] },
  reviews: { type: Array, default: () => [] },
  bundles: { type: Array, default: () => [] }
})

const cart = useCart()
const prefs = usePrefs()
const cardImgRefs = {}
const setCardImgRef = (el, id) => { if (el) cardImgRefs[id] = el }
const email = ref('')

// Triptych center slider slides
const slideIdx = ref(0)
const heroSlides = [
  {
    image: '/images/v1/hero-center-clean.jpg',
    headline: 'Đam mê, ở một đẳng cấp khác.',
    name: 'HPI RS4 SPORT 3',
    specs: '1:10 / 4WD / Drift Spec',
    price: 6490000,
    link: '/products?q=drift'
  },
  {
    image: '/images/toys/rc-drift-1.jpg',
    headline: 'Đỉnh cao kiểm soát, tốc độ từng mili-giây.',
    name: 'KYOSHO MINI-Z AWD',
    specs: '1:28 / AWD / Precision Drift',
    price: 4950000,
    link: '/products?q=mini-z'
  },
  {
    image: '/images/toys/traxxas-slash-1.jpg',
    headline: 'Uy lực thuần khiết trên mọi địa hình.',
    name: 'TRAXXAS SLASH 4X4 VXL',
    specs: '1:10 / 4WD / Brushless 95km/h',
    price: 16900000,
    link: '/products?q=slash'
  }
]

// 6 Categories with custom self-drawn monochrome vehicle silhouettes
const categories = [
  {
    num: '01',
    name: 'Xe Drift',
    to: { path: '/products', query: { type: 'RC', q: 'drift' } },
    svg: `<svg viewBox="0 0 64 24" width="46" height="18" fill="currentColor"><path d="M3 17h4c.4-2.2 2.3-3.8 4.6-3.8s4.2 1.6 4.6 3.8h25.6c.4-2.2 2.3-3.8 4.6-3.8s4.2 1.6 4.6 3.8h6.6v-2.2c0-.8-.3-1.6-.9-2.2l-4.5-4.5c-.8-.8-1.9-1.3-3-1.3H36l-8.5-5.2C26.5 1.2 25.3.8 24 .8H11.5c-1.5 0-2.8.9-3.4 2.2L3.5 12c-.3.6-.5 1.3-.5 2v3zm8.6 2.2c-1.8 0-3.2-1.4-3.2-3.2s1.4-3.2 3.2-3.2 3.2 1.4 3.2 3.2-1.4 3.2-3.2 3.2zm34.8 0c-1.8 0-3.2-1.4-3.2-3.2s1.4-3.2 3.2-3.2 3.2 1.4 3.2 3.2-1.4 3.2-3.2 3.2zM24 3.2l7 4.2H12.8l3.6-4.2H24z"/></svg>`
  },
  {
    num: '02',
    name: 'Xe địa hình',
    to: { path: '/products', query: { type: 'RC' } },
    svg: `<svg viewBox="0 0 64 28" width="44" height="20" fill="currentColor"><path d="M2 19h4c.5-2.8 2.9-4.8 5.8-4.8s5.3 2 5.8 4.8h20.8c.5-2.8 2.9-4.8 5.8-4.8s5.3 2 5.8 4.8h5v-5.2c0-1.1-.9-2-2-2H56l-3.2-8.5c-.4-1.1-1.4-1.8-2.6-1.8H18c-1.1 0-2.1.6-2.6 1.6L12 9.5H4c-1.1 0-2 .9-2 2V19zm9.8 4c-2.3 0-4.2-1.9-4.2-4.2s1.9-4.2 4.2-4.2 4.2 1.9 4.2 4.2-1.9 4.2-4.2 4.2zm32.4 0c-2.3 0-4.2-1.9-4.2-4.2s1.9-4.2 4.2-4.2 4.2 1.9 4.2 4.2-1.9 4.2-4.2 4.2zM19 4h30l2.6 7H16.2L19 4z"/></svg>`
  },
  {
    num: '03',
    name: 'Mô hình 1:64',
    to: { path: '/products', query: { scale: '1:64' } },
    svg: `<svg viewBox="0 0 60 22" width="42" height="16" fill="currentColor"><path d="M4 15h4.2c.4-2 2.1-3.5 4.2-3.5s3.8 1.5 4.2 3.5h20.8c.4-2 2.1-3.5 4.2-3.5s3.8 1.5 4.2 3.5H58v-3c0-1-.6-1.9-1.5-2.3l-5-2.5c-.7-.4-1.5-.6-2.3-.6H38L29 2c-.8-.6-1.8-1-2.8-1H14c-1.2 0-2.3.6-2.9 1.6L6 10H3c-1.1 0-2 .9-2 2v3h3zm8.4 2.5c-1.5 0-2.7-1.2-2.7-2.7s1.2-2.7 2.7-2.7 2.7 1.2 2.7 2.7-1.2 2.7-2.7 2.7zm29.2 0c-1.5 0-2.7-1.2-2.7-2.7s1.2-2.7 2.7-2.7 2.7 1.2 2.7 2.7-1.2 2.7-2.7 2.7z"/></svg>`
  },
  {
    num: '04',
    name: 'Mô hình 1:18',
    to: { path: '/products', query: { scale: '1:18' } },
    svg: `<svg viewBox="0 0 64 24" width="46" height="18" fill="currentColor"><path d="M57 5h4v1.8h-2.5v4.5c0 .6-.3 1.2-.8 1.6l-2.7 2.1h-2.6c-.4-2.2-2.3-3.8-4.6-3.8s-4.2 1.6-4.6 3.8H18.8c-.4-2.2-2.3-3.8-4.6-3.8s-4.2 1.6-4.6 3.8H3v-2.5c0-1.1.6-2.1 1.6-2.6l6.8-3.4c2.2-1.1 4.5-2.8 7-4.2C22.6 1.8 27.2 1 32 1c6 0 11.5 2.1 16 6.2l3 2.8H57V5zM14.2 19c-1.8 0-3.2-1.4-3.2-3.2s1.4-3.2 3.2-3.2 3.2 1.4 3.2 3.2-1.4 3.2-3.2 3.2zm30.4 0c-1.8 0-3.2-1.4-3.2-3.2s1.4-3.2 3.2-3.2 3.2 1.4 3.2 3.2-1.4 3.2-3.2 3.2z"/></svg>`
  },
  {
    num: '05',
    name: 'Điều khiển',
    to: { path: '/products', query: { type: 'REMOTE' } },
    svg: `<svg viewBox="0 0 24 32" width="18" height="24" fill="currentColor"><path d="M11 1h2v4h-2V1zm-3 5h6c1.1 0 2 .9 2 2v2.5c1.4.3 2.5 1.5 2.5 3s-1.1 2.7-2.5 3V23c0 1.1-.9 2-2 2h-1l-1 6H8l1.5-6H8c-1.1 0-2-.9-2-2v-4.5c-.8-.4-1.5-1.1-1.8-2l-1.2-3.2c-.3-.9.3-1.8 1.2-1.8h3.8V8c0-1.1.9-2 2-2zm4.5 9c.8 0 1.5-.7 1.5-1.5S13.3 12 12.5 12s-1.5.7-1.5 1.5.7 1.5 1.5 1.5z"/></svg>`
  },
  {
    num: '06',
    name: 'Pin & Linh kiện',
    to: { path: '/products', query: { grp: 'ACCESSORY' } },
    svg: `<svg viewBox="0 0 48 24" width="36" height="18" fill="currentColor"><rect x="2" y="5" width="38" height="16" rx="2" stroke="currentColor" stroke-width="1.8" fill="none"/><rect x="6" y="8" width="12" height="10" rx="1"/><rect x="22" y="8" width="14" height="10" rx="1"/><path d="M40 9h4v8h-4" fill="currentColor"/><path d="M12 5V2m8 3V2" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/></svg>`
  }
]

// --- 3. CATEGORY NAVIGATION MECHANICAL ANIMATION STATE ---
const catNavInnerRef = ref(null)
const catItemRefs = ref([])
const setCatItemRef = (el, idx) => {
  if (el) {
    catItemRefs.value[idx] = el.$el || el
  }
}

const activeCatIndex = ref(0)
const launchDir = ref('right')
const isLaunching = ref(false)
const animKey = ref(0)
let launchTimer = null

const indicatorStyle = ref({
  transform: 'translate3d(0, 0, 0)',
  width: '16.666%',
  opacity: 1
})

const updateIndicator = () => {
  const el = catItemRefs.value[activeCatIndex.value]
  if (el && catNavInnerRef.value) {
    const parentRect = catNavInnerRef.value.getBoundingClientRect()
    const itemRect = el.getBoundingClientRect()
    const left = itemRect.left - parentRect.left + (catNavInnerRef.value.scrollLeft || 0)
    indicatorStyle.value = {
      transform: `translate3d(${left}px, 0, 0)`,
      width: `${itemRect.width}px`,
      opacity: 1
    }
  }
}

const onCatSelect = (idx, e) => {
  if (idx !== activeCatIndex.value) {
    launchDir.value = idx > activeCatIndex.value ? 'right' : 'left'
    activeCatIndex.value = idx
  } else {
    launchDir.value = 'right'
  }
  
  if (launchTimer) clearTimeout(launchTimer)
  isLaunching.value = false
  animKey.value++
  nextTick(() => {
    isLaunching.value = true
    updateIndicator()
    launchTimer = setTimeout(() => {
      isLaunching.value = false
    }, 850)
  })
}

const onCatFocus = (idx) => {
  if (idx !== activeCatIndex.value) {
    launchDir.value = idx > activeCatIndex.value ? 'right' : 'left'
    activeCatIndex.value = idx
    isLaunching.value = false
    animKey.value++
    nextTick(() => {
      isLaunching.value = true
      updateIndicator()
      if (launchTimer) clearTimeout(launchTimer)
      launchTimer = setTimeout(() => {
        isLaunching.value = false
      }, 850)
    })
  }
}

let resizeObserver = null
onMounted(() => {
  nextTick(() => {
    updateIndicator()
  })
  window.addEventListener('resize', updateIndicator)
  if (typeof ResizeObserver !== 'undefined' && catNavInnerRef.value) {
    resizeObserver = new ResizeObserver(() => {
      updateIndicator()
    })
    resizeObserver.observe(catNavInnerRef.value)
  }
})

onUnmounted(() => {
  window.removeEventListener('resize', updateIndicator)
  if (resizeObserver) resizeObserver.disconnect()
  if (launchTimer) clearTimeout(launchTimer)
})

// Shopping Grid filter tabs
const activeFilter = ref('all')
const filterTabs = [
  { key: 'all', label: 'Tất cả' },
  { key: 'rc', label: 'Xe RC' },
  { key: 'model', label: 'Mô hình' },
  { key: 'under5m', label: 'Dưới 5 triệu' }
]

// The 4 curated flagship collector products with ultra high-res studio photos
// Synchronized with live props.products if available
const curatedProducts = computed(() => {
  const pList = props.products || []
  const findMatch = (nameTerm, fallbackId) => pList.find(p => p.name?.toLowerCase().includes(nameTerm.toLowerCase())) || { id: fallbackId }

  const xmaxx = findMatch('X-Maxx', 23)
  const porsche = findMatch('911', 12)
  const trx4 = findMatch('TRX-4', 24)
  const skyline = findMatch('Skyline', 1)

  return [
    {
      id: xmaxx.id || 23,
      tag: 'Bán chạy',
      name: xmaxx.name || 'Traxxas X-Maxx 8S',
      scaleType: xmaxx.scale ? `${xmaxx.scale} / ${xmaxx.type}` : '1:5 / Xe RC địa hình',
      rating: xmaxx.rating || 4.9,
      reviews: xmaxx.reviewCount || 128,
      price: xmaxx.price || 29990000,
      image: '/images/v1/prod-1-clean.jpg',
      category: 'rc'
    },
    {
      id: porsche.id || 12,
      tag: 'Mới về',
      name: porsche.name || 'Porsche 911 GT3 RS',
      scaleType: porsche.scale ? `${porsche.scale} / Mô hình die-cast` : '1:18 / Mô hình die-cast',
      rating: porsche.rating || 4.9,
      reviews: porsche.reviewCount || 67,
      price: porsche.price || 2890000,
      image: '/images/v1/prod-2-clean.jpg',
      category: 'model'
    },
    {
      id: trx4.id || 24,
      tag: 'Bán chạy',
      name: trx4.name || 'Traxxas TRX-4 Defender',
      scaleType: trx4.scale ? `${trx4.scale} / Xe RC crawler` : '1:10 / Xe RC crawler',
      rating: trx4.rating || 4.8,
      reviews: trx4.reviewCount || 96,
      price: trx4.price || 12490000,
      image: '/images/v1/prod-3-clean.jpg',
      category: 'rc'
    },
    {
      id: skyline.id || 1,
      tag: 'Mới về',
      name: skyline.name || 'Nissan Skyline GT-R R34',
      scaleType: skyline.scale ? `${skyline.scale} / Mô hình die-cast` : '1:18 / Mô hình die-cast',
      rating: skyline.rating || 4.9,
      reviews: skyline.reviewCount || 54,
      price: skyline.price || 1890000,
      image: '/images/v1/prod-4-clean.jpg',
      category: 'model'
    }
  ]
})

// Synchronized Customer Reviews
const displayReviews = computed(() => {
  if (props.reviews && props.reviews.length > 0) {
    return props.reviews.map(r => ({
      id: r.id,
      author: r.author || 'Khách hàng ARES',
      rating: r.rating || 5,
      comment: r.comment,
      productName: r.productName,
      role: 'Đã mua ' + (r.productName || 'xe mô hình')
    }))
  }
  return [
    { id: 'c1', author: 'Trần Hoàng Nam', rating: 5, comment: 'Chất lượng sơn và độ hoàn thiện của chiếc Porsche GT3 RS vượt xa mong đợi. Nước sơn metallic sâu và ánh sáng kim loại phản chiếu rất sắc sảo.', productName: 'Porsche 911 GT3 RS', role: 'Collector · Hà Nội (Đã mua Porsche 911 GT3 RS)' },
    { id: 'c2', author: 'Đặng Quốc Việt', rating: 5, comment: 'Traxxas X-Maxx 8S lực dã man! Nhảy dốc bãi cát Hải Phòng cực êm. Kỹ thuật ARES test xe và tư vấn pin sạc rất tận tình, chuyên nghiệp.', productName: 'Traxxas X-Maxx', role: 'RC Enthusiast · Hải Phòng (Đã mua Traxxas X-Maxx)' },
    { id: 'c3', author: 'Lê Minh Tuấn', rating: 5, comment: 'Sàn đấu giá rất minh bạch, xe hiếm Skyline R34 nguyên seal hộp mica bảo vệ chuẩn bảo tàng. Rất đáng giá cho người chơi xe lâu năm.', productName: 'Nissan Skyline GT-R R34', role: 'Die-cast Member · TP. Hồ Chí Minh (Đã trúng đấu giá)' }
  ]
})

const filteredProducts = computed(() => {
  const items = curatedProducts.value
  if (activeFilter.value === 'rc') return items.filter(p => p.category === 'rc')
  if (activeFilter.value === 'model') return items.filter(p => p.category === 'model')
  if (activeFilter.value === 'under5m') return items.filter(p => p.price < 5000000)
  return items
})

const toggleWish = prod => {
  prefs.toggleWish({ id: prod.id, name: prod.name, price: prod.price, images: [prod.image] })
}

const addToCart = (prod, e) => {
  cart.add({
    productId: prod.id,
    name: prod.name,
    image: prod.image,
    unitPrice: prod.price,
    quantity: 1,
    stock: 10
  })
  const imgEl = cardImgRefs[prod.id] || e.currentTarget
  flyToCart(prod.image, imgEl)
  toast(`Đã thêm “${prod.name}” vào giỏ hàng`)
}

const onNewsletter = () => {
  if (email.value) {
    toast(`Cảm ơn bạn đã đăng ký hội viên ARES Collector Club với email: ${email.value}`)
    email.value = ''
  }
}
</script>

<style scoped>
.v1-home {
  background: #ffffff;
  color: #111111;
  font-family: 'Be Vietnam Pro', -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
  padding-bottom: 24px;
}

/* 1. SUBHEADER METADATA STRIP */
.v1-meta-strip {
  border-bottom: 1px solid #e5e5e7;
  background: #ffffff;
  height: 38px;
  display: flex;
  align-items: center;
}
.v1-meta-inner {
  width: 100%;
  max-width: 1480px;
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 0.72rem;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #737373;
  font-weight: 600;
}
.v1-meta-right {
  color: #111111;
  text-decoration: none;
  transition: color 0.15s ease;
}
.v1-meta-right:hover {
  color: #6e1c24;
}

/* 2. MAIN FIRST FOLD: EDITORIAL TRIPTYCH */
.v1-triptych {
  width: 100%;
  border-bottom: 1px solid #e5e5e7;
  background: #000000;
}
.v1-triptych-inner {
  display: grid;
  grid-template-columns: 24% 52% 24%;
  height: 440px;
  width: 100%;
}
.v1-panel {
  position: relative;
  overflow: hidden;
  display: block;
  text-decoration: none;
  background: #111111;
}
.v1-panel-img {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.5s ease;
}
.v1-panel:hover .v1-panel-img {
  transform: scale(1.03);
}
.v1-panel-shade {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0,0,0,0.05) 0%, rgba(0,0,0,0.3) 50%, rgba(0,0,0,0.85) 100%);
}
.v1-panel-caption {
  position: absolute;
  left: 24px;
  right: 24px;
  bottom: 24px;
  z-index: 2;
  color: #ffffff;
}
.v1-panel-kicker {
  display: block;
  font-size: 0.72rem;
  letter-spacing: 0.14em;
  text-transform: uppercase;
  font-weight: 700;
  opacity: 0.85;
  margin-bottom: 4px;
}
.v1-panel-title {
  font-size: 1.15rem;
  font-weight: 600;
  line-height: 1.25;
  margin: 0 0 8px;
  color: #ffffff;
}
.v1-panel-link {
  font-size: 0.8rem;
  font-weight: 500;
  color: #e5e5e7;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: color 0.15s ease;
}
.v1-panel:hover .v1-panel-link {
  color: #ffffff;
  text-decoration: underline;
}

/* CENTER PANEL */
.v1-panel-center {
  position: relative;
  overflow: hidden;
  border-left: 1px solid rgba(255,255,255,0.15);
  border-right: 1px solid rgba(255,255,255,0.15);
}
.v1-center-header {
  position: absolute;
  top: 36px;
  left: 36px;
  z-index: 2;
  max-width: 440px;
}
.v1-center-slogan {
  font-size: 1.85rem;
  font-weight: 500;
  line-height: 1.2;
  color: #111111;
  letter-spacing: -0.02em;
  margin: 0;
}

/* FLOATING PRODUCT STRIP IN CENTER PANEL */
.v1-product-strip {
  position: absolute;
  left: 20px;
  right: 110px;
  bottom: 20px;
  z-index: 3;
  background: rgba(255,255,255,0.96);
  border: 1px solid #e5e5e7;
  padding: 10px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
}
.v1-strip-meta {
  display: flex;
  flex-direction: column;
}
.v1-strip-name {
  font-weight: 700;
  font-size: 0.95rem;
  color: #111111;
  letter-spacing: 0.02em;
}
.v1-strip-sub {
  font-size: 0.76rem;
  color: #737373;
}
.v1-strip-price {
  font-weight: 700;
  font-size: 1.05rem;
  color: #111111;
  white-space: nowrap;
}
.v1-strip-btn {
  background: #6e1c24;
  color: #ffffff;
  text-decoration: none;
  font-size: 0.82rem;
  font-weight: 600;
  padding: 9px 18px;
  white-space: nowrap;
  transition: background 0.15s ease;
}
.v1-strip-btn:hover {
  background: #56141a;
  color: #ffffff;
}

/* SLIDER INDEX */
.v1-slider-index {
  position: absolute;
  right: 20px;
  bottom: 25px;
  z-index: 3;
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 0.78rem;
  font-weight: 600;
  color: #737373;
}
.v1-slide-dot {
  background: none;
  border: none;
  color: #8c8c8c;
  font: inherit;
  font-weight: 600;
  cursor: pointer;
  padding: 2px 4px;
  transition: color 0.15s ease;
}
.v1-slide-dot.on {
  color: #111111;
  font-weight: 800;
}
.v1-slide-sep {
  opacity: 0.5;
}
.v1-slide-total {
  color: #8c8c8c;
}

/* 3. CATEGORY NAVIGATION WITH MINI SILHOUETTES & MECHANICAL DYNAMICS */
.v1-catnav {
  background: #ffffff;
  border-bottom: 1px solid #e5e5e7;
  position: relative;
  user-select: none;
}
.v1-catnav-inner {
  max-width: 1480px;
  margin: 0 auto;
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  height: 62px;
  position: relative;
}

/* Seamless Sliding Active Indicator */
.v1-cat-indicator {
  position: absolute;
  top: 0;
  bottom: 0;
  left: 0;
  height: 100%;
  pointer-events: none;
  z-index: 1;
  transition: transform 580ms cubic-bezier(0.22, 1, 0.36, 1), width 580ms cubic-bezier(0.22, 1, 0.36, 1);
  will-change: transform, width;
}
.v1-cat-indicator-bg {
  position: absolute;
  inset: 0;
  background: rgba(110, 28, 36, 0.038); /* Xám pha đỏ rất nhạt */
}
.v1-cat-indicator-line {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2.5px;
  background: #6e1c24; /* Gạch chân đỏ rượu */
}

/* Category Item Link */
.v1-cat-item {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 0 16px;
  text-decoration: none;
  color: #111111;
  z-index: 2;
  outline: none;
  cursor: pointer;
  -webkit-tap-highlight-color: transparent;
  transition: color 220ms ease;
}
.v1-cat-item:first-child::before {
  content: '';
  position: absolute;
  left: 0;
  top: 50%;
  transform: translateY(-50%);
  width: 1px;
  height: 26px;
  background: #ebebeb;
  pointer-events: none;
}
.v1-cat-item:focus-visible {
  outline: 2px solid #6e1c24;
  outline-offset: -2px;
}

/* Mechanical Responding Divider */
.v1-cat-divider {
  position: absolute;
  right: 0;
  top: 50%;
  transform: translateY(-50%) scaleY(1);
  width: 1px;
  height: 26px;
  background: #ebebeb;
  transition: transform 260ms cubic-bezier(0.22, 1, 0.36, 1), opacity 260ms ease, background-color 200ms ease;
  pointer-events: none;
}
.v1-cat-item:hover .v1-cat-divider,
.v1-cat-item:focus-visible .v1-cat-divider,
.v1-cat-item:active .v1-cat-divider {
  transform: translateY(-50%) scaleY(0.55);
  opacity: 0.45;
  background: #6e1c24;
}

/* Number Index */
.v1-cat-num {
  font-size: 0.72rem;
  color: #999999;
  font-weight: 600;
  letter-spacing: 0.05em;
  transition: color 220ms ease;
  display: inline-block;
  will-change: transform, opacity;
}
.v1-cat-item.is-active .v1-cat-num {
  color: #6e1c24;
}

/* Vehicle Box & Icon */
.v1-cat-vehicle-box {
  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  height: 26px;
}
.v1-cat-icon {
  display: inline-flex;
  align-items: center;
  color: #222222;
  transition: transform 260ms cubic-bezier(0.22, 1, 0.36, 1), color 220ms ease;
  will-change: transform;
}
.v1-cat-item.is-active .v1-cat-icon {
  color: #6e1c24;
}

/* Ground Streak / Skid Mark Under Vehicle */
.v1-cat-skid-line {
  position: absolute;
  bottom: 0px;
  left: 2px;
  right: 2px;
  height: 1.5px;
  background: #333333;
  opacity: 0;
  pointer-events: none;
  border-radius: 1px;
}

/* Category Label Name */
.v1-cat-name {
  font-size: 0.88rem;
  font-weight: 600;
  white-space: nowrap;
  transition: color 220ms ease;
  display: inline-block;
  will-change: transform, opacity;
}
.v1-cat-item.is-active .v1-cat-name {
  color: #6e1c24;
  font-weight: 700;
}

/* 1. HOVER, FOCUS & MOBILE TOUCH REACTION */
.v1-cat-item:hover .v1-cat-icon,
.v1-cat-item:focus-visible .v1-cat-icon,
.v1-cat-item:active .v1-cat-icon {
  transform: translate3d(7px, -2px, 0);
  color: #6e1c24;
}
.v1-cat-item:hover .v1-cat-name,
.v1-cat-item:focus-visible .v1-cat-name,
.v1-cat-item:active .v1-cat-name {
  color: #6e1c24;
}

/* 2. CLICK SELECTION MECHANICAL KEYFRAME ANIMATIONS */
/* Car Launch Rightwards */
@keyframes v1-car-launch-right {
  0% {
    transform: translate3d(0, 0, 0);
  }
  16% {
    /* Lấy đà lùi khoảng 5px, nhún nhẹ đuôi xe */
    transform: translate3d(-5px, 1.2px, 0);
  }
  48% {
    /* Tiến lên 24px, đầu xe ngóc nhẹ */
    transform: translate3d(24px, -1.5px, 0);
  }
  72% {
    /* Hồi vị qua lố nhẹ 2px */
    transform: translate3d(-2px, 0.6px, 0);
  }
  88% {
    /* Độ nảy nhẹ như hệ thống treo dập dao động */
    transform: translate3d(1px, -0.2px, 0);
  }
  100% {
    transform: translate3d(0, 0, 0);
  }
}

/* Car Launch Leftwards */
@keyframes v1-car-launch-left {
  0% {
    transform: translate3d(0, 0, 0);
  }
  16% {
    /* Lấy đà lùi theo hướng đối diện */
    transform: translate3d(5px, 1.2px, 0);
  }
  48% {
    /* Tiến mạnh sang trái 24px */
    transform: translate3d(-24px, -1.5px, 0);
  }
  72% {
    /* Hồi vị qua lố */
    transform: translate3d(2px, 0.6px, 0);
  }
  88% {
    /* Độ nảy nhẹ hệ thống treo */
    transform: translate3d(-1px, -0.2px, 0);
  }
  100% {
    transform: translate3d(0, 0, 0);
  }
}

/* Skid Line Rightwards */
@keyframes v1-skid-right {
  0% {
    transform: scaleX(0);
    transform-origin: left center;
    opacity: 0.85;
  }
  30% {
    transform: scaleX(1);
    transform-origin: left center;
    opacity: 0.75;
  }
  100% {
    transform: scaleX(1.4) translate3d(16px, 0, 0);
    transform-origin: left center;
    opacity: 0;
  }
}

/* Skid Line Leftwards */
@keyframes v1-skid-left {
  0% {
    transform: scaleX(0);
    transform-origin: right center;
    opacity: 0.85;
  }
  30% {
    transform: scaleX(1);
    transform-origin: right center;
    opacity: 0.75;
  }
  100% {
    transform: scaleX(1.4) translate3d(-16px, 0, 0);
    transform-origin: right center;
    opacity: 0;
  }
}

/* Category Name: Trượt lên nhẹ rồi trở lại từ dưới (380ms) */
@keyframes v1-text-shift {
  0% {
    transform: translate3d(0, 0, 0);
    opacity: 1;
  }
  30% {
    transform: translate3d(0, -6px, 0);
    opacity: 0.25;
  }
  40% {
    transform: translate3d(0, 6px, 0);
    opacity: 0.25;
  }
  100% {
    transform: translate3d(0, 0, 0);
    opacity: 1;
  }
}

/* Index Number: Xuất hiện trễ khoảng 80-100ms (320ms, delay 90ms) */
@keyframes v1-num-stagger {
  0% {
    transform: translate3d(0, 0, 0);
    opacity: 0.6;
  }
  35% {
    transform: translate3d(0, -4px, 0);
    opacity: 0.25;
  }
  55% {
    transform: translate3d(0, 4px, 0);
    opacity: 0.35;
  }
  100% {
    transform: translate3d(0, 0, 0);
    opacity: 0.95;
  }
}

/* Animation trigger classes */
.v1-cat-item.is-launch-right .v1-cat-icon {
  animation: v1-car-launch-right 780ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
}
.v1-cat-item.is-launch-left .v1-cat-icon {
  animation: v1-car-launch-left 780ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
}
.v1-cat-item.is-launch-right .v1-cat-skid-line {
  animation: v1-skid-right 620ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
}
.v1-cat-item.is-launch-left .v1-cat-skid-line {
  animation: v1-skid-left 620ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
}
.v1-cat-item.is-launching .v1-cat-name {
  animation: v1-text-shift 380ms cubic-bezier(0.22, 1, 0.36, 1) forwards;
}
.v1-cat-item.is-launching .v1-cat-num {
  animation: v1-num-stagger 320ms cubic-bezier(0.22, 1, 0.36, 1) 90ms forwards;
}

/* Responsive & Reduced Motion */
@media (max-width: 1024px) {
  .v1-catnav-inner {
    overflow-x: auto;
    scrollbar-width: none;
    -webkit-overflow-scrolling: touch;
  }
  .v1-catnav-inner::-webkit-scrollbar {
    display: none;
  }
  .v1-cat-item {
    min-width: 160px;
  }
}

@media (prefers-reduced-motion: reduce) {
  .v1-cat-indicator,
  .v1-cat-icon,
  .v1-cat-name,
  .v1-cat-num,
  .v1-cat-skid-line,
  .v1-cat-divider {
    transition: none !important;
    animation: none !important;
  }
}

/* CONTAINER */
.v1-container {
  max-width: 1480px;
  margin: 0 auto;
  padding: 0 32px;
}

/* 4. PRODUCT SHOPPING GRID SECTION */
.v1-shop-section {
  padding: 40px 0 24px;
}
.v1-shop-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid #e5e5e7;
  margin-bottom: 24px;
  flex-wrap: wrap;
  gap: 16px;
}
.v1-shop-title-wrap {
  display: flex;
  align-items: center;
  gap: 32px;
  flex-wrap: wrap;
}
.v1-shop-title {
  font-size: 1.2rem;
  font-weight: 700;
  letter-spacing: 0.04em;
  margin: 0;
  color: #111111;
  text-transform: uppercase;
}
.v1-shop-filters {
  display: flex;
  gap: 20px;
}
.v1-filter-tab {
  background: none;
  border: none;
  padding: 6px 0;
  font-size: 0.92rem;
  font-weight: 500;
  color: #737373;
  cursor: pointer;
  position: relative;
  transition: color 0.15s ease;
}
.v1-filter-tab:hover {
  color: #111111;
}
.v1-filter-tab.active {
  color: #111111;
  font-weight: 700;
}
.v1-filter-tab.active::after {
  content: '';
  position: absolute;
  bottom: -17px;
  left: 0;
  right: 0;
  height: 2px;
  background: #6e1c24;
}
.v1-shop-all {
  font-size: 0.88rem;
  font-weight: 600;
  color: #111111;
  text-decoration: none;
  transition: color 0.15s ease;
}
.v1-shop-all:hover {
  color: #6e1c24;
}

/* 4-COLUMN CONSISTENT PRODUCT GRID */
.v1-product-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
}
.v1-card {
  display: flex;
  flex-direction: column;
  position: relative;
  background: #ffffff;
}
.v1-card-top {
  position: absolute;
  top: 10px;
  left: 10px;
  right: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 5;
  pointer-events: none;
}
.v1-card-tag {
  border: 1px solid #6e1c24;
  color: #6e1c24;
  font-size: 0.72rem;
  font-weight: 700;
  padding: 2px 7px;
  background: rgba(255,255,255,0.92);
  letter-spacing: 0.02em;
}
.v1-card-wish {
  pointer-events: auto;
  background: none;
  border: none;
  color: #888888;
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.15s ease, transform 0.15s ease;
}
.v1-card-wish:hover, .v1-card-wish.active {
  color: #6e1c24;
  transform: scale(1.1);
}
.v1-card-image-wrap {
  display: block;
  aspect-ratio: 16/10;
  background: #f4f4f6;
  overflow: hidden;
  position: relative;
}
.v1-card-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
}
.v1-card:hover .v1-card-img {
  transform: scale(1.03);
}

.v1-card-body {
  padding: 14px 2px 4px;
  display: flex;
  flex-direction: column;
  flex: 1;
}
.v1-card-name {
  font-weight: 700;
  font-size: 0.95rem;
  color: #111111;
  text-decoration: none;
  margin-bottom: 2px;
  line-height: 1.3;
  transition: color 0.15s ease;
}
.v1-card-name:hover {
  color: #6e1c24;
}
.v1-card-sub {
  font-size: 0.78rem;
  color: #737373;
  margin-bottom: 6px;
}
.v1-card-rating {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 12px;
}
.v1-stars {
  display: flex;
  color: #111111;
}
.v1-rate-text {
  font-size: 0.74rem;
  color: #737373;
}
.v1-card-bottom-row {
  margin-top: auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.v1-card-price {
  font-size: 1.08rem;
  font-weight: 800;
  color: #111111;
  font-feature-settings: 'tnum';
}
.v1-card-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}
.v1-card-compare {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 0.76rem;
  color: #737373;
  cursor: pointer;
  user-select: none;
}
.v1-card-compare input {
  accent-color: #6e1c24;
  cursor: pointer;
}
.v1-card-buy-btn {
  width: 34px;
  height: 34px;
  background: #6e1c24;
  color: #ffffff;
  border: none;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background-color 0.15s ease, transform 0.15s ease;
}
.v1-card-buy-btn:hover {
  background: #56141a;
  transform: scale(1.05);
}

/* 5. BENTO EDITORIAL SPOTLIGHT */
.v1-bento-section {
  margin: 48px 0;
  border-top: 1px solid #e5e5e7;
  padding-top: 32px;
}
.v1-eyebrow {
  display: block;
  font-size: 0.72rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: #6e1c24;
  margin-bottom: 4px;
}
.v1-section-title {
  font-size: 1.15rem;
  font-weight: 700;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  margin: 0;
  color: #111111;
}
.v1-bento-grid {
  display: grid;
  grid-template-columns: 1.4fr 1fr;
  grid-template-rows: 220px 220px;
  gap: 20px;
  margin-top: 20px;
}
.v1-bento-card {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
  padding: 24px;
  text-decoration: none;
  color: #ffffff;
  background: #111111;
}
.v1-bento-main {
  grid-row: span 2;
  padding: 36px;
}
.v1-bento-bg {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.4s ease;
}
.v1-bento-card:hover .v1-bento-bg {
  transform: scale(1.03);
}
.v1-bento-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, rgba(0,0,0,0.1) 0%, rgba(0,0,0,0.45) 50%, rgba(0,0,0,0.9) 100%);
}
.v1-bento-content {
  position: relative;
  z-index: 2;
}
.v1-bento-tag {
  display: inline-block;
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  color: #ffffff;
  background: #6e1c24;
  padding: 3px 8px;
  margin-bottom: 10px;
}
.v1-bento-content h4 {
  font-size: 1.25rem;
  font-weight: 700;
  color: #ffffff;
  margin: 0 0 8px;
  line-height: 1.3;
}
.v1-bento-content p {
  font-size: 0.85rem;
  color: #d1d1d6;
  line-height: 1.5;
  margin: 0 0 14px;
  max-width: 480px;
}
.v1-bento-btn {
  display: inline-block;
  background: #ffffff;
  color: #111111;
  font-size: 0.82rem;
  font-weight: 700;
  padding: 8px 18px;
  transition: background 0.15s ease, color 0.15s ease;
}
.v1-bento-card:hover .v1-bento-btn {
  background: #6e1c24;
  color: #ffffff;
}
.v1-bento-link {
  font-size: 0.82rem;
  font-weight: 600;
  color: #ffffff;
  text-decoration: underline;
}

/* 6. LIVE AUCTIONS */
.v1-section {
  margin: 48px 0;
  border-top: 1px solid #e5e5e7;
  padding-top: 32px;
}
.v1-sub-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 20px;
}
.v1-view-more {
  font-size: 0.85rem;
  font-weight: 600;
  color: #111111;
  text-decoration: none;
  transition: color 0.15s ease;
}
.v1-view-more:hover {
  color: #6e1c24;
}
.v1-auction-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}
.v1-auction-card {
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border: 1px solid #e5e5e7;
  text-decoration: none;
  color: #111111;
  transition: border-color 0.2s ease;
}
.v1-auction-card:hover {
  border-color: #111111;
}
.v1-auc-img {
  position: relative;
  aspect-ratio: 16/10;
  overflow: hidden;
  background: #1a1a1a;
}
.v1-auc-img img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
}
.v1-auction-card:hover .v1-auc-img img {
  transform: scale(1.04);
}
.v1-auc-badge {
  position: absolute;
  top: 12px;
  left: 12px;
  font-size: 0.72rem;
  font-weight: 700;
  color: #ffffff;
  background: #111111;
  padding: 3px 8px;
  letter-spacing: 0.04em;
}
.v1-auc-badge.LIVE {
  background: #6e1c24;
}
.v1-auc-info {
  padding: 18px;
  display: flex;
  flex-direction: column;
  flex: 1;
}
.v1-auc-info h4 {
  font-size: 1rem;
  font-weight: 700;
  margin: 0 0 10px;
  line-height: 1.35;
}
.v1-auc-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 14px;
}
.v1-auc-label {
  font-size: 0.8rem;
  color: #737373;
}
.v1-auc-val {
  font-size: 1.15rem;
  font-weight: 800;
  color: #6e1c24;
  font-feature-settings: 'tnum';
}
.v1-auc-foot {
  margin-top: auto;
  padding-top: 12px;
  border-top: 1px solid #f0f0f2;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.v1-auc-timer {
  font-size: 0.78rem;
  color: #737373;
}
.v1-auc-btn {
  font-size: 0.84rem;
  font-weight: 700;
  color: #111111;
  transition: color 0.15s ease;
}
.v1-auction-card:hover .v1-auc-btn {
  color: #6e1c24;
}

/* 7. GRID 4 */
.v1-grid-4 {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

/* 8. MANIFESTO & PHILOSOPHY */
.v1-manifesto-section {
  margin: 56px 0;
  background: #fafafa;
  border: 1px solid #e5e5e7;
  padding: 48px 40px;
}
.v1-manifesto-header {
  margin-bottom: 36px;
  text-align: center;
}
.v1-manifesto-title {
  font-size: 1.3rem;
  font-weight: 700;
  letter-spacing: 0.05em;
  margin: 6px 0 0;
  color: #111111;
  text-transform: uppercase;
}
.v1-manifesto-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 40px;
}
.v1-manifesto-col {
  display: flex;
  flex-direction: column;
}
.v1-manifesto-num {
  font-size: 1.6rem;
  font-weight: 800;
  color: #6e1c24;
  letter-spacing: -0.02em;
  margin-bottom: 8px;
}
.v1-manifesto-col h4 {
  font-size: 1rem;
  font-weight: 700;
  margin: 0 0 10px;
  letter-spacing: 0.02em;
  color: #111111;
}
.v1-manifesto-col p {
  font-size: 0.88rem;
  color: #555555;
  line-height: 1.6;
  margin: 0;
}

/* 9. REVIEWS */
.v1-reviews-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
}
.v1-review-card {
  background: #ffffff;
  border: 1px solid #e5e5e7;
  padding: 24px;
  display: flex;
  flex-direction: column;
}
.v1-rev-stars {
  color: #111111;
  font-size: 0.9rem;
  letter-spacing: 2px;
  margin-bottom: 12px;
}
.v1-rev-quote {
  font-size: 0.9rem;
  color: #333333;
  line-height: 1.6;
  margin: 0 0 20px;
  flex: 1;
}
.v1-rev-author b {
  display: block;
  font-size: 0.92rem;
  color: #111111;
}
.v1-rev-author small {
  font-size: 0.78rem;
  color: #737373;
}

/* 10. TRUST BAR */
.v1-trust-bar {
  border-top: 1px solid #e5e5e7;
  border-bottom: 1px solid #e5e5e7;
  background: #ffffff;
  margin-top: 48px;
}
.v1-trust-inner {
  max-width: 1480px;
  margin: 0 auto;
  padding: 0 32px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-around;
}
.v1-trust-item {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 0.88rem;
  font-weight: 600;
  color: #222222;
}
.v1-trust-sep {
  width: 1px;
  height: 24px;
  background: #e5e5e7;
}

/* 11. VIP CLUB NEWSLETTER */
.v1-club-section {
  background: #111111;
  color: #ffffff;
  padding: 48px 0;
  margin-top: 36px;
}
.v1-club-inner {
  max-width: 1480px;
  margin: 0 auto;
  padding: 0 32px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 40px;
  flex-wrap: wrap;
}
.v1-club-content h3 {
  font-size: 1.4rem;
  font-weight: 700;
  margin: 6px 0 8px;
  letter-spacing: 0.02em;
}
.v1-club-content p {
  font-size: 0.88rem;
  color: #a1a1aa;
  margin: 0;
  max-width: 580px;
}
.v1-club-form {
  display: flex;
  gap: 10px;
  flex: 0 1 480px;
}
.v1-club-form input {
  flex: 1;
  height: 44px;
  padding: 0 16px;
  background: #1e1e1e;
  border: 1px solid #333333;
  color: #ffffff;
  outline: none;
  font-size: 0.9rem;
  font-family: inherit;
}
.v1-club-form input:focus {
  border-color: #6e1c24;
}
.v1-club-btn {
  background: #6e1c24;
  color: #ffffff;
  border: none;
  padding: 0 24px;
  font-size: 0.88rem;
  font-weight: 700;
  cursor: pointer;
  white-space: nowrap;
  transition: background 0.15s ease;
}
.v1-club-btn:hover {
  background: #56141a;
}

/* RESPONSIVE */
@media (max-width: 1200px) {
  .v1-triptych-inner {
    grid-template-columns: 1fr;
    height: auto;
  }
  .v1-panel-left, .v1-panel-right {
    height: 240px;
  }
  .v1-panel-center {
    height: 380px;
    border-left: none;
    border-right: none;
    border-top: 1px solid rgba(255,255,255,0.15);
    border-bottom: 1px solid rgba(255,255,255,0.15);
  }
  .v1-catnav-inner {
    grid-template-columns: repeat(3, 1fr);
    height: auto;
  }
  .v1-cat-item {
    height: 52px;
    border-bottom: 1px solid #ebebeb;
  }
  .v1-product-grid, .v1-grid-4 {
    grid-template-columns: repeat(2, 1fr);
  }
  .v1-bento-grid {
    grid-template-columns: 1fr;
    grid-template-rows: auto;
  }
  .v1-manifesto-grid, .v1-reviews-grid, .v1-auction-grid {
    grid-template-columns: 1fr;
    gap: 24px;
  }
}
@media (max-width: 768px) {
  .v1-catnav-inner {
    grid-template-columns: repeat(2, 1fr);
  }
  .v1-product-grid, .v1-grid-4 {
    grid-template-columns: 1fr;
  }
  .v1-trust-inner {
    flex-wrap: wrap;
    height: auto;
    padding: 16px;
    gap: 16px;
  }
  .v1-trust-sep {
    display: none;
  }
  .v1-club-form {
    flex-direction: column;
    width: 100%;
  }
}
</style>
