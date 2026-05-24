<template>
  <article class="student-school-card" @click="$emit('open', school)">
    <div class="student-school-card__cover">
      <img v-if="school.coverImage" :src="school.coverImage" :alt="schoolName">
      <span v-else>{{ schoolName }}</span>
    </div>
    <div class="student-school-card__body">
      <div class="student-school-card__main">
        <h2>{{ schoolName }}</h2>
        <FavoriteButton
          v-if="showFavorite"
          :active="favorite"
          :loading="favoriteLoading"
          @click="$emit('favorite', school)"
        />
      </div>
      <div class="student-school-card__meta">
        <span>{{ school.district || '区县待完善' }}</span>
        <span>参考分 {{ school.scoreMin || '不限' }}</span>
      </div>
      <p v-if="school.summary || school.intro || school.introduction" class="student-school-card__intro">
        {{ school.summary || school.intro || school.introduction }}
      </p>
      <div v-if="school.hotMajors || school.lodging" class="student-school-card__tags">
        <span v-if="school.hotMajors">{{ school.hotMajors }}</span>
        <span v-if="school.lodging">{{ lodgingText }}</span>
      </div>
    </div>
  </article>
</template>

<script>
import FavoriteButton from '@/components/FavoriteButton'

export default {
  name: 'SchoolCard',
  components: { FavoriteButton },
  props: {
    school: {
      type: Object,
      required: true
    },
    favorite: {
      type: Boolean,
      default: false
    },
    showFavorite: {
      type: Boolean,
      default: true
    },
    favoriteLoading: {
      type: Boolean,
      default: false
    }
  },
  computed: {
    schoolName() {
      return this.school.schoolName || this.school.name || '学校名称待完善'
    },
    lodgingText() {
      const map = {
        1: '可住校',
        2: '不住校'
      }
      return map[this.school.lodging] || '住宿待确认'
    }
  }
}
</script>
