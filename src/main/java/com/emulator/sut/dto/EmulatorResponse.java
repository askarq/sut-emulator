package com.emulator.sut.dto;

public class EmulatorResponse {

    private String mdmid;
    private String status;

    public EmulatorResponse() {
    }

    public EmulatorResponse(String mdmid, String status) {
        this.mdmid = mdmid;
        this.status = status;
    }

    public String getMdmid() {
        return mdmid;
    }

    public void setMdmid(String mdmid) {
        this.mdmid = mdmid;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}