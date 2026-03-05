package at.ac.tgm.echoguard.converter;


import at.ac.tgm.echoguard.dto.*;
import at.ac.tgm.echoguard.entity.*;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel="spring")
public interface NoiseDataConverter {

    NoiseDataConverter INSTANCE = Mappers.getMapper(NoiseDataConverter.class);

    SensorRawDto toDto(SensorRawEntity entity);
    NoiseSecondDto toDto(NoiseSecondEntity entity);
    NoiseMinuteDto toDto(NoiseMinuteEntity entity);
    NoiseHourDto toDto(NoiseHourEntity entity);
    NoiseDayDto toDto(NoiseDayEntity entity);

}
