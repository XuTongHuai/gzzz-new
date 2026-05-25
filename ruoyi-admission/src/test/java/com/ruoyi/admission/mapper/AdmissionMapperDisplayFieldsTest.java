package com.ruoyi.admission.mapper;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class AdmissionMapperDisplayFieldsTest
{
    @Test
    void majorMapperSelectsSchoolDisplayName() throws IOException
    {
        String xml = readMapper("AdmMajorMapper.xml");

        assertTrue(xml.contains("property=\"schoolname\""));
        assertTrue(xml.contains("left join adm_school"));
        assertTrue(xml.contains("s.school_name"));
    }

    @Test
    void studentMapperSelectsReferrerDisplayName() throws IOException
    {
        String xml = readMapper("AdmStudentMapper.xml");

        assertTrue(xml.contains("property=\"referrername\""));
        assertTrue(xml.contains("left join adm_referrer"));
        assertTrue(xml.contains("r.referrer_name"));
    }

    @Test
    void leadMapperSelectsAllRelatedDisplayNames() throws IOException
    {
        String xml = readMapper("AdmLeadMapper.xml");

        assertTrue(xml.contains("property=\"studentname\""));
        assertTrue(xml.contains("property=\"referrername\""));
        assertTrue(xml.contains("property=\"schoolname\""));
        assertTrue(xml.contains("left join adm_student"));
        assertTrue(xml.contains("left join adm_referrer"));
        assertTrue(xml.contains("left join adm_school"));
    }

    @Test
    void commissionMapperSelectsAllRelatedDisplayNames() throws IOException
    {
        String xml = readMapper("AdmCommissionMapper.xml");

        assertTrue(xml.contains("property=\"studentname\""));
        assertTrue(xml.contains("property=\"referrername\""));
        assertTrue(xml.contains("property=\"schoolname\""));
        assertTrue(xml.contains("left join adm_student"));
        assertTrue(xml.contains("left join adm_referrer"));
        assertTrue(xml.contains("left join adm_school"));
    }

    private String readMapper(String fileName) throws IOException
    {
        String path = "mapper/admission/" + fileName;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(path))
        {
            if (inputStream == null)
            {
                throw new IOException("Mapper not found: " + path);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8).toLowerCase();
        }
    }
}
