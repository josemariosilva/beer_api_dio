package one.digitalinnovation.beerstock.service;

import one.digitalinnovation.beerstock.dto.BeerDTO;
import one.digitalinnovation.beerstock.entity.Beer;
import one.digitalinnovation.beerstock.enums.BeerType;
import one.digitalinnovation.beerstock.exception.BeerAlreadyRegisteredException;
import one.digitalinnovation.beerstock.exception.BeerNotFoundException;
import one.digitalinnovation.beerstock.exception.BeerStockExceededException;
import one.digitalinnovation.beerstock.mapper.BeerMapper;
import one.digitalinnovation.beerstock.repository.BeerRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeerServiceTest {

    @Mock
    private BeerRepository beerRepository;

    @InjectMocks
    private BeerService beerService; // usa BeerMapper.INSTANCE internamnte

    // helper builders
    private BeerDTO createBeerDTO() {
        return BeerDTO.builder()
                .id(1L)
                .name("Heineken")
                .brand("Heineken")
                .max(50)
                .quantity(10)
                .type(BeerType.LAGER)
                .build();
    }

    private Beer createBeerEntity() {
        BeerDTO dto = createBeerDTO();
        return BeerMapper.INSTANCE.toModel(dto);
    }

    @Test
    void whenBeerInformedThenItShouldBeCreated() throws BeerAlreadyRegisteredException {
        BeerDTO beerDTO = createBeerDTO();
        Beer beer = createBeerEntity();

        when(beerRepository.findByName(beerDTO.getName())).thenReturn(Optional.empty());
        when(beerRepository.save(ArgumentMatchers.any(Beer.class))).thenReturn(beer);

        var created = beerService.createBeer(beerDTO);

        assertThat(created).isNotNull();
        assertThat(created.getName()).isEqualTo(beerDTO.getName());
        verify(beerRepository).save(ArgumentMatchers.any(Beer.class));
    }

    @Test
    void whenAlreadyRegisteredBeerInformedThenAnExceptionShouldBeThrown() {
        BeerDTO beerDTO = createBeerDTO();
        Beer beer = createBeerEntity();

        when(beerRepository.findByName(beerDTO.getName())).thenReturn(Optional.of(beer));

        assertThatThrownBy(() -> beerService.createBeer(beerDTO))
                .isInstanceOf(BeerAlreadyRegisteredException.class);

        verify(beerRepository, never()).save(any(Beer.class));
    }

    @Test
    void whenValidBeerNameIsGivenThenReturnABeer() throws BeerNotFoundException {
        Beer beer = createBeerEntity();
        when(beerRepository.findByName(beer.getName())).thenReturn(Optional.of(beer));

        var dto = beerService.findByName(beer.getName());

        assertThat(dto).isNotNull();
        assertThat(dto.getName()).isEqualTo(beer.getName());
    }

    @Test
    void whenNotRegisteredBeerNameIsGivenThenThrowException() {
        when(beerRepository.findByName("Inexistente")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> beerService.findByName("Inexistente"))
                .isInstanceOf(BeerNotFoundException.class);
    }

    @Test
    void whenListBeerIsCalledThenReturnAListOfBeers() {
        Beer beer = createBeerEntity();
        when(beerRepository.findAll()).thenReturn(List.of(beer));

        List<BeerDTO> beers = beerService.listAll();

        assertThat(beers).isNotEmpty();
        assertThat(beers).hasSize(1);
        assertThat(beers.get(0).getName()).isEqualTo(beer.getName());
    }

    @Test
    void whenListBeerIsCalledThenReturnAnEmptyList() {
        when(beerRepository.findAll()).thenReturn(Collections.emptyList());

        List<BeerDTO> beers = beerService.listAll();

        assertThat(beers).isEmpty();
    }

    @Test
    void whenExclusionIsCalledWithValidIdThenABeerShouldBeDeleted() throws BeerNotFoundException {
        Beer beer = createBeerEntity();
        when(beerRepository.findById(beer.getId())).thenReturn(Optional.of(beer));
        doNothing().when(beerRepository).deleteById(beer.getId());

        beerService.deleteById(beer.getId());

        verify(beerRepository).deleteById(beer.getId());
    }

    @Test
    void whenIncrementIsCalledThenIncrementBeerStock() throws BeerNotFoundException, BeerStockExceededException {
        Beer beer = createBeerEntity();
        when(beerRepository.findById(beer.getId())).thenReturn(Optional.of(beer));
        when(beerRepository.save(any(Beer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        int increment = 5;
        var dto = beerService.increment(beer.getId(), increment);

        assertThat(dto.getQuantity()).isEqualTo(beer.getQuantity() + increment);
    }

    @Test
    void whenIncrementIsGreaterThanMaxThenThrowException() {
        Beer beer = createBeerEntity();
        when(beerRepository.findById(beer.getId())).thenReturn(Optional.of(beer));

        int bigIncrement = beer.getMax() + 1;

        assertThatThrownBy(() -> beerService.increment(beer.getId(), bigIncrement))
                .isInstanceOf(BeerStockExceededException.class);
    }
}
