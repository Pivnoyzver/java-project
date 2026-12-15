package com.data;

import lombok.NonNull;
import lombok.Value;

@Value
public class Country
{
    @NonNull String name;
    @NonNull Subregion subregion;
    long internetUsers;
    Long population;
}
