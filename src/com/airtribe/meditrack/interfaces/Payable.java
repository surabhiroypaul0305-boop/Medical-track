package com.airtribe.meditrack.interfaces;

import com.airtribe.meditrack.constants.Constants;

public interface Payable {
    public double getamount();
    public default  double getAmountWithTax(){
        return getamount() * (1 + Constants.TAX_RATE);
    }

}
