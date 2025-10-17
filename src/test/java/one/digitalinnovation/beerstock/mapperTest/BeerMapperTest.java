package one.digitalinnovation.beerstock.mapper;

import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.entity.Beer;
import one.digitalinnovation.beerstock.enums.BeerType;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;

class BeerMapperTest {

    @Test
    void whenDTOIsConvertedToEntityThenFieldsShouldMatch() {
        BeerDTO dto = BeerDTO.builder()
                .id(1L)
                .name("MappedBeer")
                .brand("Brand")
                .max(30)
                .quantity(2)
                .type(BeerType.IPA)
                .build();

        Beer beer = BeerMapper.INSTANCE.toModel(dto);

        assertThat(beer).isNotNull();
        assertThat(beer.getName()).isEqualTo(dto.getName());
        assertThat(beer.getBrand()).isEqualTo(dto.getBrand());
        assertThat(beer.getMax()).isEqualTo(dto.getMax());
        assertThat(beer.getQuantity()).isEqualTo(dto.getQuantity());
        assertThat(beer.getType()).isEqualTo(dto.getType());
    }

    @Test
    void whenEntityIsConvertedToDTOThenFieldsShouldMatch() {
        Beer beer = new Beer(1L, "MappedBeer", "Brand", 30, 2, BeerType.IPA);

        BeerDTO dto = BeerMapper.INSTANCE.toDTO(beer);

        assertThat(dto).isNotNull();
        assertThat(dto.getName()).isEqualTo(beer.getName());
        assertThat(dto.getBrand()).isEqualTo(beer.getBrand());
        assertThat(dto.getMax()).isEqualTo(beer.getMax());
        assertThat(dto.getQuantity()).isEqualTo(beer.getQuantity());
        assertThat(dto.getType()).isEqualTo(beer.getType());
    }
}
