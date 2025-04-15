/*
 * (c) Copyright 2025 Swiss Post Ltd.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ch.post.it.evoting.evotinglibraries.domain;

import static com.google.common.base.Preconditions.checkNotNull;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

public class LocalDateTimeUtils {

	private static final String DATE_TIME_PATTERN = "uuuu-MM-dd'T'HH:mm:ss";
	public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(DATE_TIME_PATTERN);

	private static final DatatypeFactory FACTORY;
	private static final String EVOTING_TIMEZONE = "Europe/Zurich";

	static {
		try {
			// Factory take a lot of time to be launched, so defining it statically just once.
			FACTORY = DatatypeFactory.newInstance();
		} catch (final DatatypeConfigurationException e) {
			throw new IllegalStateException(e);
		}
	}

	private LocalDateTimeUtils() {
		// Static usage only.
	}

	/**
	 * @return the current {@link LocalDateTime} at timezone Europe/Zurich with format {@value  DATE_TIME_PATTERN}.
	 */
	public static LocalDateTime now() {
		return LocalDateTime.now(ZoneId.of(EVOTING_TIMEZONE)).truncatedTo(ChronoUnit.SECONDS);
	}

	public static LocalDateTime parse(final String text) {
		return LocalDateTime.parse(text, DATE_TIME_FORMATTER);
	}

	public static String format(final LocalDateTime localDateTime) {
		return localDateTime.format(DATE_TIME_FORMATTER);
	}

	public static String format(final Instant instant) {
		return format(fromInstant(instant));
	}

	public static LocalDateTime fromInstant(final Instant instant) {
		return instant.atZone(ZoneId.of(EVOTING_TIMEZONE)).toLocalDateTime().truncatedTo(ChronoUnit.SECONDS);
	}

	public static XMLGregorianCalendar currentXMLGregorianCalendar() {
		return toXMLGregorianCalendar(now());
	}

	public static LocalDateTime fromXMLGregorianCalendar(final XMLGregorianCalendar xmlGregorianCalendar) {
		checkNotNull(xmlGregorianCalendar);

		try {
			return parse(xmlGregorianCalendar.toXMLFormat());
		} catch (final DateTimeParseException e) {
			throw new IllegalArgumentException(String.format("Invalid date time format. [accepted format: %s]", DATE_TIME_PATTERN));
		}
	}

	public static XMLGregorianCalendar toXMLGregorianCalendar(final LocalDateTime localDateTime) {
		checkNotNull(localDateTime);

		return FACTORY.newXMLGregorianCalendar(format(localDateTime));
	}

}
