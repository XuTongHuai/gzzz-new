<template>
  <article class="student-school-card" @click="$emit('open', school)">
    <div class="student-school-card__body">
      <div class="student-school-card__cover">
        <img v-if="school.coverImage" :src="school.coverImage" :alt="schoolName">
        <span v-else>{{ shortName }}</span>
      </div>
      <div class="student-school-card__content">
        <h2>{{ schoolName }}</h2>
        <div class="student-school-card__meta">
          <span>{{ school.district || '区县待完善' }}</span>
          <span>参考分 {{ school.scoreMin || '不限' }}</span>
        </div>
        <p v-if="school.summary || school.intro || school.introduction" class="student-school-card__intro">
          {{ school.summary || school.intro || school.introduction }}
        </p>
        <div v-if="school.hotMajors || school.lodging || tuitionText" class="student-school-card__tags">
          <span v-if="school.hotMajors">{{ school.hotMajors }}</span>
          <span v-if="school.lodging">{{ lodgingText }}</span>
          <span v-if="tuitionText">{{ tuitionText }}</span>
        </div>
      </div>
      <FavoriteButton
        v-if="showFavorite"
        :active="favorite"
        :loading="favoriteLoading"
        @click="$emit('favorite', school)"
      />
    </div>
    <div v-if="matchText" class="student-school-card__match">{{ matchText }}</div>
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
    shortName() {
      return this.schoolName.replace('赣州', '').replace('职业学校', '职校')
    },
    lodgingText() {
      const map = {
        1: '可住宿',
        2: '不可住宿'
      }
      return map[this.school.lodging] || '住宿待确认'
    },
    tuitionText() {
      if (this.school.tuitionMin && this.school.tuitionMax) {
        return this.school.tuitionMin + '-' + this.school.tuitionMax + '元'
      }
      if (this.school.tuitionMin) {
        return this.school.tuitionMin + '元起'
      }
      return ''
    },
    matchText() {
      return this.school.matchReason || this.school.recommendReason || ''
    }
  }
}
</script>
