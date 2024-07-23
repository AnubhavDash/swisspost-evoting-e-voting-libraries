/*
 * (c) Copyright 2024 Swiss Post Ltd.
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
package ch.post.it.evoting.evotinglibraries.domain.electoralmodel;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;

public record ElectionInformation(Election election,
								  @JsonSetter(nulls = Nulls.AS_EMPTY)
								  List<Candidate> candidates,
								  @JsonSetter(nulls = Nulls.AS_EMPTY)
								  List<ch.post.it.evoting.evotinglibraries.domain.electoralmodel.List> lists,
								  EmptyList emptyList,
								  @JsonSetter(nulls = Nulls.AS_EMPTY)
								  List<WriteInCandidate> writeInCandidates) {
}
