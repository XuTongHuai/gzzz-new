package com.ruoyi.admission.domain;

import java.math.BigDecimal;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 招生学校对象 adm_school
 */
public class AdmSchool extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 学校ID */
    private Long schoolId;

    /** 学校名称 */
    @Excel(name = "学校名称")
    private String schoolName;

    /** 所在区县 */
    @Excel(name = "所在区县")
    private String district;

    /** 地址 */
    @Excel(name = "地址")
    private String address;

    /** 封面图 */
    private String coverImage;

    /** 联系电话 */
    @Excel(name = "联系电话")
    private String contactPhone;

    /** 招生老师 */
    @Excel(name = "招生老师")
    private String recruiterName;

    /** 招生计划 */
    @Excel(name = "招生计划")
    private Integer planCount;

    /** 录取分数参考 */
    @Excel(name = "录取分数参考")
    private Integer scoreMin;

    /** 热门专业摘要 */
    @Excel(name = "热门专业摘要")
    private String hotMajors;

    /** 住宿情况（0未知 1可住宿 2不可住宿） */
    @Excel(name = "住宿情况", readConverterExp = "0=未知,1=可住宿,2=不可住宿")
    private String lodging;

    /** 最低学费 */
    @Excel(name = "最低学费")
    private BigDecimal tuitionMin;

    /** 最高学费 */
    @Excel(name = "最高学费")
    private BigDecimal tuitionMax;

    /** 返佣金额 */
    @Excel(name = "返佣金额")
    private BigDecimal commissionAmount;

    /** 学校简介 */
    private String intro;

    /** 状态（0正常 1停用） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=停用")
    private String status;

    public Long getSchoolId()
    {
        return schoolId;
    }

    public void setSchoolId(Long schoolId)
    {
        this.schoolId = schoolId;
    }

    public String getSchoolName()
    {
        return schoolName;
    }

    public void setSchoolName(String schoolName)
    {
        this.schoolName = schoolName;
    }

    public String getDistrict()
    {
        return district;
    }

    public void setDistrict(String district)
    {
        this.district = district;
    }

    public String getAddress()
    {
        return address;
    }

    public void setAddress(String address)
    {
        this.address = address;
    }

    public String getCoverImage()
    {
        return coverImage;
    }

    public void setCoverImage(String coverImage)
    {
        this.coverImage = coverImage;
    }

    public String getContactPhone()
    {
        return contactPhone;
    }

    public void setContactPhone(String contactPhone)
    {
        this.contactPhone = contactPhone;
    }

    public String getRecruiterName()
    {
        return recruiterName;
    }

    public void setRecruiterName(String recruiterName)
    {
        this.recruiterName = recruiterName;
    }

    public Integer getPlanCount()
    {
        return planCount;
    }

    public void setPlanCount(Integer planCount)
    {
        this.planCount = planCount;
    }

    public Integer getScoreMin()
    {
        return scoreMin;
    }

    public void setScoreMin(Integer scoreMin)
    {
        this.scoreMin = scoreMin;
    }

    public String getHotMajors()
    {
        return hotMajors;
    }

    public void setHotMajors(String hotMajors)
    {
        this.hotMajors = hotMajors;
    }

    public String getLodging()
    {
        return lodging;
    }

    public void setLodging(String lodging)
    {
        this.lodging = lodging;
    }

    public BigDecimal getTuitionMin()
    {
        return tuitionMin;
    }

    public void setTuitionMin(BigDecimal tuitionMin)
    {
        this.tuitionMin = tuitionMin;
    }

    public BigDecimal getTuitionMax()
    {
        return tuitionMax;
    }

    public void setTuitionMax(BigDecimal tuitionMax)
    {
        this.tuitionMax = tuitionMax;
    }

    public BigDecimal getCommissionAmount()
    {
        return commissionAmount;
    }

    public void setCommissionAmount(BigDecimal commissionAmount)
    {
        this.commissionAmount = commissionAmount;
    }

    public String getIntro()
    {
        return intro;
    }

    public void setIntro(String intro)
    {
        this.intro = intro;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this,ToStringStyle.MULTI_LINE_STYLE)
            .append("schoolId", getSchoolId())
            .append("schoolName", getSchoolName())
            .append("district", getDistrict())
            .append("address", getAddress())
            .append("coverImage", getCoverImage())
            .append("contactPhone", getContactPhone())
            .append("recruiterName", getRecruiterName())
            .append("planCount", getPlanCount())
            .append("scoreMin", getScoreMin())
            .append("hotMajors", getHotMajors())
            .append("lodging", getLodging())
            .append("tuitionMin", getTuitionMin())
            .append("tuitionMax", getTuitionMax())
            .append("commissionAmount", getCommissionAmount())
            .append("intro", getIntro())
            .append("status", getStatus())
            .append("createBy", getCreateBy())
            .append("createTime", getCreateTime())
            .append("updateBy", getUpdateBy())
            .append("updateTime", getUpdateTime())
            .append("remark", getRemark())
            .toString();
    }
}
