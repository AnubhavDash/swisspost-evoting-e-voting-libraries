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
package ch.post.it.evoting.evotinglibraries.multitenancy.multitenancy.configuration;

import static com.google.common.base.Preconditions.checkNotNull;

public class TenantProperty {
	private DatasourceProperty datasource;
	private DirectTrustProperty directTrust;

	public DatasourceProperty getDatasource() {
		return datasource;
	}

	public void setDatasource(final DatasourceProperty datasource) {
		checkNotNull(datasource);
		this.datasource = datasource;
	}

	public DirectTrustProperty getDirectTrust() {
		return directTrust;
	}

	public void setDirectTrust(final DirectTrustProperty directTrust) {
		checkNotNull(directTrust);
		this.directTrust = directTrust;
	}
}
