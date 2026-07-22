package com.adi.ShreeBalaJiSettringHouseApp.dto;

import java.time.LocalDate;

public class ReturnItemsRequest {
    private LocalDate returnDate;
    
    private Double returnedPatree = 0.0;
    private Double returnedBally = 0.0;
    private Double returnedChahali = 0.0;
    private Double returnedPhrma = 0.0;

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public Double getReturnedPatree() {
        return returnedPatree;
    }

    public void setReturnedPatree(Double returnedPatree) {
        this.returnedPatree = returnedPatree;
    }

    public Double getReturnedBally() {
        return returnedBally;
    }

    public void setReturnedBally(Double returnedBally) {
        this.returnedBally = returnedBally;
    }

    public Double getReturnedChahali() {
        return returnedChahali;
    }

    public void setReturnedChahali(Double returnedChahali) {
        this.returnedChahali = returnedChahali;
    }

    public Double getReturnedPhrma() {
        return returnedPhrma;
    }

    public void setReturnedPhrma(Double returnedPhrma) {
        this.returnedPhrma = returnedPhrma;
    }
}
