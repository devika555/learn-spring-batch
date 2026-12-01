package com.example.learnbatch.chunkprocessing.processors;

import com.example.learnbatch.chunkprocessing.model.PersonName;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.batch.infrastructure.item.ItemProcessor;


public class PersonItemProcessor implements ItemProcessor<PersonName, PersonName> {

    private static final Logger log = LoggerFactory.getLogger(PersonItemProcessor.class);

    @Override
    public PersonName process(final PersonName person) {
        final String firstName = person.firstName().toUpperCase();
        final String lastName = person.lastName().toUpperCase();

        final PersonName transformedPerson = new PersonName(firstName, lastName);

        log.info("Converting ({}) into ({})", person, transformedPerson);

        return transformedPerson;
    }

}