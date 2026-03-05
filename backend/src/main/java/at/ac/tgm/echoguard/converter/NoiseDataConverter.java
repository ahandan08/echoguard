package at.ac.tgm.echoguard.converter;


import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel="spring")
public interface NoiseDataConverter {

    NoiseDataConverter INSTANCE = Mappers.getMapper(NoiseDataConverter.class);

}
