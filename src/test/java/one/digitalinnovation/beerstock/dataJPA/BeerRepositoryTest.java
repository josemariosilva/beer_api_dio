package one.digitalinnovation.beerstock.repository;

import one.digitalinnovation.beerstock.entity.Beer;
import one.digitalinnovation.beerstock.enums.BeerType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;


import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@DataJpaTest
class BeerRepositoryTest {

    @Autowired
    private BeerRepository beerRepository;

    @Test
    void whenFindByNameThenReturnBeer() {
        Beer beer = new Beer();
        beer.setName("TestBeer");
        beer.setBrand("Brand");
        beer.setMax(20);
        beer.setQuantity(5);
        beer.setType(BeerType.ALE);

        beerRepository.save(beer);

        Optional<Beer> found = beerRepository.findByName("TestBeer");

        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("TestBeer");
    }

    @Test
    void whenFindByNameNotFoundThenReturnEmptyOptional() {
        Optional<Beer> found = beerRepository.findByName("NoSuchBeer");

        assertThat(found).isNotPresent();
    }
}
