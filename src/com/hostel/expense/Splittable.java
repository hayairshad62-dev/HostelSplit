package com.hostel.expense;

import com.hostel.exception.InvalidSplitException;

public interface Splittable {
    double split(int roommates) throws InvalidSplitException;
}
