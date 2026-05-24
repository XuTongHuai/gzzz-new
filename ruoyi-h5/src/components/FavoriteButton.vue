<template>
  <button
    class="student-favorite-button"
    :class="{ 'is-active': active, 'is-loading': loading }"
    type="button"
    :disabled="loading"
    :aria-pressed="active ? 'true' : 'false'"
    @click.stop="$emit('click')"
  >
    <i :class="loading ? 'el-icon-loading' : active ? 'el-icon-star-on' : 'el-icon-star-off'"></i>
  </button>
</template>

<script>
export default {
  name: 'FavoriteButton',
  props: {
    active: {
      type: Boolean,
      default: false
    },
    loading: {
      type: Boolean,
      default: false
    }
  }
}
</script>
