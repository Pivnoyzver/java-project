package com.data;

import lombok.NonNull;
import lombok.Value;

@Value
public class Subregion
{
    @NonNull String name;
    @NonNull Region region;
}
