/*
 * (c) Copyright 2026 Swiss Post Ltd.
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

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

import javax.xml.datatype.DatatypeConfigurationException;
import javax.xml.datatype.DatatypeFactory;
import javax.xml.datatype.XMLGregorianCalendar;

public class LocalDateUtils {

	private static final String DATE_PATTERN = "uuuu-MM-dd";
	public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);

	private static final DatatypeFactory FACTORY;

	static {
		try {
			// Factory take a lot of time to be launched, so defining it statically just once.
			FACTORY = DatatypeFactory.newInstance();
		} catch (final DatatypeConfigurationException e) {
			throw new IllegalStateException(e);
		}
	}

	private LocalDateUtils() {
		// Static usage only.
	}

	public static LocalDate now() {
		return LocalDate.now(ZoneId.of("Europe/Zurich"));
	}

	public static LocalDate parse(final String text) {
		return LocalDate.parse(text, DATE_FORMATTER);
	}

	public static String format(final LocalDate localDate) {
		return localDate.format(DATE_FORMATTER);
	}

	public static XMLGregorianCalendar currentXMLGregorianCalendar() {
		return toXMLGregorianCalendar(now());
	}

	public static LocalDate fromXMLGregorianCalendar(final XMLGregorianCalendar xmlGregorianCalendar) {
		checkNotNull(xmlGregorianCalendar);

		try {
			return parse(xmlGregorianCalendar.toXMLFormat());
		} catch (final DateTimeParseException _) {
			throw new IllegalArgumentException(String.format("Invalid date format. [accepted format: %s]", DATE_PATTERN));
		}
	}

	public static XMLGregorianCalendar toXMLGregorianCalendar(final LocalDate localDate) {
		checkNotNull(localDate);

		return FACTORY.newXMLGregorianCalendar(format(localDate));
	}

}
