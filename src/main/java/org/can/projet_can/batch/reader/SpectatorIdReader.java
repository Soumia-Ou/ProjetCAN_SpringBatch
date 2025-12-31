package org.can.projet_can.batch.reader;

import org.can.projet_can.repository.SpectatorEntryRepository;
import org.springframework.batch.item.ItemReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Iterator;
import java.util.List;

@Component
public class SpectatorIdReader implements ItemReader<String> {

    @Autowired
    private SpectatorEntryRepository spectatorEntryRepository;

    private Iterator<String> spectatorIdIterator;

    @Override
    public String read() throws Exception {
        if (spectatorIdIterator == null) {
            List<String> allSpectatorIds = spectatorEntryRepository.findAllDistinctSpectatorIds();
            spectatorIdIterator = allSpectatorIds.iterator();
        }

        return spectatorIdIterator.hasNext() ? spectatorIdIterator.next() : null;
    }
}