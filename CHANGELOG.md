## 4.19.0

- Swift 컨테이너·객체 이름을 라이브러리가 percent 인코딩함(객체 이름의 `/` 는 그대로). 이전에는 이름을 경로에 그대로 넣어 `#` 뒤가 잘리거나 `?` 뒤가 query 가 되어 다른 객체를 다뤘고, `%` 가 든 이름은 httpclient·http-connector 에서 요청을 보내지 못했고, httpclient 는 한글 이름을 `??` 로 보냈음. 빈 이름, `/` 가 든 컨테이너 이름, `.`·`..` 조각이 든 이름은 `IllegalArgumentException`. `X-Copy-From` 헤더도 인코딩함
- 로드밸런서 통계의 `total_connections` 가 `Integer` 범위(약 21억)를 넘으면 응답을 읽지 못해 `stats(...)` 호출 전체가 실패하던 문제를 고침. 대상: Octavia `loadBalancerV2().stats`·`listenerV2().stats`, Neutron LBaaS v2 `loadbalancer().stats`, LBaaS v1 `lbPool().stats`. 새 메서드 `getTotalConnectionsLong()` 이 `Long` 으로 값을 줌. `getTotalConnections()` 는 deprecated 이고, 값이 `Integer` 범위를 넘으면 `ArithmeticException` 을 던짐

## 4.18.0

- 포크가 추가한 Cinder·Keystone·Nova·Neutron API 의 생성·수정·동작 호출 76개가 404 에 `null` 이나 빈 값을 돌려주던 문제를 고침 — 이제 README 의 404 규칙대로 상태 404 의 `ResponseException` 을 던짐. 대상 메서드는 MIGRATION 참고. 원본에서 이어받은 생성·수정 API 는 아래 네 종류를 빼고 이전과 같음
- 같은 API 의 목록과 자원 일부(metadata·tags·topology·`extraSpecs` 등) 조회 85개도 404 에 빈 값이나 `null` 대신 상태 404 의 `ResponseException` 을 던짐. id·key 로 하나를 찾는 조회(`get(id)`·`metadataItem`·`getDefault` 등)는 이전처럼 `null`
- 원본 API 중 404 를 알 수 없던 호출을 고침: Heat `templates().validateTemplate(...)`·`validateTemplateByURL(...)` 은 404 를 검증 성공으로 돌려줬으나 이제 `isValid()==false`. 알람 `update(...)`(Ceilometer·Aodh)와 `meters().putSamples(...)` 는 404 를 무시했으나 이제 예외를 던짐. Murano `actions().cast(...)` 는 `NullPointerException` 대신 상태 404 의 예외를 던짐
- CI: Maven 배포본 다운로드 재시도, `actions/checkout`·`actions/setup-java` v5

## 4.17.0

- Neutron `netQosPolicy()` 와 `netQosPolicyBandwidthLimitRule()` 의 `create`·`update` 가 404(qos extension 꺼짐, 없는 policy·rule)에 `null` 을 돌려주던 문제를 고침 — 이제 상태 404 의 `ResponseException` 을 던짐. `get`·`list`·`delete` 의 404 동작은 이전과 같음
- Neutron port update 로 `extra_dhcp_opts` 의 옵션을 지울 수 있음: `Builders.extraDhcpOpt().optName(...).optValue(null)` 이 `"opt_value": null` 을 보냄(IPv6 옵션은 `ipVersion(6)` 도 지정). 이전에는 `opt_value` 키가 빠져 Neutron 이 400 으로 거절했음
- 테스트: Octavia·QoS live 테스트는 서비스나 extension 이 없으면 실패하지 않고 skip

## 4.16.0

- GBP `PolicyRule.isEnabled()` 가 `enabled` 대신 `shared` 값을 돌려주던 문제를 고침 — `get()`·`list()` 로 받은 규칙을 `update()` 하면 요청 본문의 `enabled` 에 `shared` 값이 실려, `enabled=true`·`shared=false` 이면 `"enabled": false` 가 나가 규칙이 꺼지고 `enabled=false`·`shared=true` 이면 반대로 켜질 수 있었음. 응답에 `enabled` 만 있고 `shared` 가 없으면 `isEnabled()` 가 `NullPointerException` 이었음. `builder` 로만 만든 객체가 `enabled`·`shared` 를 항상 `false` 로 보내는 것은 이전과 같음
- Neutron port 의 `extra_dhcp_opts` 를 고침: `port().create(port)`·`create(List)` 가 `PortBuilder.extraDhcpOpt(...)` 로 지정한 옵션을 보내지 않던 문제, 옵션마다 `opt_name`·`opt_value` 와 함께 `optName`·`optValue` 를 중복으로 보내 Neutron 이 `No valid key specs matched` 400 으로 거절하던 문제(builder 로 옵션을 넣은 update 와, 4.15.0 에서도 옵션이 있는 포트를 `get()` 으로 받아 그대로 `update()` 한 경우 — MIGRATION `# 4.14 → 4.15` 의 "`get()` 으로 받은 포트를 그대로 넘겨도 이제 성공합니다" 는 이 경우에는 맞지 않았음)
- Neutron `Port.getExtraDhcpOpts()`(응답·builder 의 `extra_dhcp_opts`), `ExtraDhcpOptCreate.getIpVersion()`, `ExtraDhcpOptBuilder.ipVersion(Integer)`(`ip_version`, 4 또는 6; 지정하지 않으면 보내지 않아 Neutron 기본 4). 응답의 `ip_version` 은 이제 `getIpVersion()` 으로 읽고 update 때 그대로 보냄(이전에는 응답에서 버렸음)
- Neutron SFC(`sfc().portpairs()`·`portpairgroups()`·`portchains()`·`flowclassifiers()`)와 GBP(`gbp()` 의 `l2Policy`·`l3Policy`·`externalSegment`·`natPool`·`policyTarget`·`policyRule`·`policyRuleSet`·`networkPolicyService`)의 `update(id, model)` 가 본문에 `id` 와 `project_id`(GBP 는 `tenant_id`)를 더 이상 보내지 않음 — Neutron 코어 API 는 수정할 수 없는 속성(`allow_put=False`)이 본문에 있으면 값과 무관하게 400 으로 거절하며, networking-sfc 는 네 리소스 모두 `id`·`tenant_id` 를 `allow_put=False` 로 정의함(GBP 는 소스로 확인하지 못했고 SFC·GBP 모두 실서버로는 확인하지 않음). 넘긴 객체는 이전처럼 바뀌지 않고, builder 로 지정한 나머지 값은 그대로 보냄. 서버가 수정을 허용하지 않아 그대로 두면 거절되는 속성은 아직 보내므로 `get()` 으로 받은 객체를 그대로 넘기면 여전히 거절될 수 있음 — networking-sfc 소스(`sfc.py`·`flowclassifier.py`)에서 `allow_put=False` 로 확인한 것: flow classifier 의 `ethertype`·`protocol`·`*_ip_prefix`·`*_port_range_*`·`logical_*`·`l7_parameters`(수정 가능한 것은 `name`·`description` 뿐), SFC 의 `*_parameters`, port pair 의 `ingress`·`egress`, port chain 의 `chain_id`. 지우면 사용자가 builder 로 지정한 값이 조용히 사라지므로 보내서 서버가 오류로 알리게 둠. GBP 의 `network_id`·`l3_policy_id`·`ip_version`·`port_address_translation`(둘 다 원시 타입이라 builder 로 지정하지 않아도 항상 보냄) 등은 서버가 수정을 허용하는지 확인하지 못함
- GBP `l2Policy` builder 의 `networkId(...)` 가 `network_id` 대신 `id` 에 값을 넣던 문제를 고침 — 지정한 network id 가 전송되지 않고 `id` 가 그 값으로 채워졌음
- GBP builder 결함 3건을 고침: `NetworkServicePolicy.toBuilder()` 가 현재 값을 버리고 빈 builder 를 돌려주던 문제(이제 `name` 등 현재 값을 이어받음. 다른 GBP 모델과 같이 원본 객체를 감싸므로 builder 로 바꾼 값이 원본에도 반영되며, 이전에는 원본과 무관한 빈 객체였음), `PolicyClassifierUpdate.toBuilder()` 가 `null` 을 돌려주던 문제(이제 builder 를 돌려줌), `PolicyClassifier`·`PolicyClassifierUpdate` builder 의 `portRangeMin`·`portRangeMax` 를 같은 쪽으로 반복 호출하면 값이 이어붙던 문제(`portRangeMin(1).portRangeMin(2)` 가 `"2:1"` 이었음) — 이제 같은 쪽을 다시 부르면 그 쪽 값을 교체해 `"2"` 가 되고, `min(1).max(9).min(2)` 는 `"2:9"`. 이미 `"a:b"` 인 객체를 `toBuilder()`/`from()` 으로 이어받아 `portRangeMin(c)` 하면 기존 max 를 유지해 `"c:b"`. 한 번씩만 부르는 경우(`"a"`, `"b"`, `"a:b"`)와 기존 값이 단일 숫자인 객체에 한 번 부르는 경우의 결과와 전송되는 `port_range` 형식은 이전과 같음. 단위 테스트로만 확인함(서버에서는 확인하지 않음)

## 4.15.0

- Neutron `port().update(port)` 가 넘긴 포트 객체의 `id`·`networkId`·`state`·`tenantId`·`macAddress`·`vifType`·`vifDetails` 를 `null` 로 지우던 문제를 고침 — 같은 객체로 두 번 호출하면 `NullPointerException` 이었음. 수정 본문은 이제 복사본으로 만들며, 응답에서 읽은 `created_at`·`updated_at` 을 더 이상 보내지 않음 — 이전에는 `get()` 으로 받은 포트를 그대로 넘기면 Neutron 이 `Cannot update read-only attribute created_at` 400 으로 거절했음. 응답에서 읽은 `binding:profile` 도 더 이상 다시 보내지 않고 builder `profile(...)` 로 지정했을 때만 보냄 — 최신 Neutron 기본 정책은 이 키 수정을 service 역할로 제한해 admin 토큰도 403 이었음
- Cinder `BlockQuotaSet.toBuilder()` 가 원본 객체의 `id` 를 `null` 로 지우던 문제를 고침. quota set·quota class 의 `id` 는 이제 응답에서 읽기만 하고 `updateForTenant`·`updateQuotaClass` 본문에는 보내지 않음 — 이전에는 `quotaClass(...)` 로 받은 객체를 그대로 `updateQuotaClass` 에 넘기면 `Bad key(s) in quota class set: id` 400 이었음
- httpclient connector: 멱등 요청(GET·HEAD·PUT·DELETE·OPTIONS)의 429·503 재시도가 `Retry-After` 를 상한 없이 기다리던 문제를 고침(`Retry-After: 3600` 이면 한 시간 동안 멈췄음). 이제 기다릴 시간이 30초를 넘으면 재시도하지 않고 429·503 응답을 바로 돌려줌. 30초 이하는 이전처럼 기다린 뒤 1회 재시도

## 4.14.0

- httpclient connector: 429·503 응답에서 POST·PATCH 같은 비멱등 요청을 HttpClient 5 기본 재시도 전략이 한 번 더 보내던 문제를 고침(생성 요청이 두 번 들어갈 수 있었고 `Retry-After` 만큼 기다리기도 했음). 이제 GET·HEAD·PUT·DELETE·OPTIONS 만 이전처럼 1회 재시도하고 비멱등 요청은 첫 응답을 그대로 돌려줌. I/O 오류 재시도는 이전과 같음(멱등 요청만)
- Neutron `netQosPolicy().update(...)`·`netQosPolicyBandwidthLimitRule().update(...)` 가 넘긴 객체의 `id` 를 `null` 로 지우던 문제를 고침 — 같은 객체로 두 번 호출하면 `NullPointerException` 이었음. bandwidth limit rule 의 `id` 는 이제 응답에서 읽기만 하고 생성·수정 본문에는 보내지 않음
- Cinder `volumes().resetState(volumeId, Status)` 가 `error_*` 상태를 Cinder 값으로 보냄: `ERROR_EXTENDING`→`error_extending`, `ERROR_BACKING_UP`→`error_backing-up`, `ERROR_DELETING`·`ERROR_RESTORING`·`ERROR_MANAGING` 도 같음(이전에는 `error-extending` 처럼 보내 400). 그 밖의 상태와 `Volume.Status.value()`·`toString()` 은 이전과 같음
- Nova `ServerCreateBuilder.accessIPv4(String)`·`accessIPv6(String)`(서버 생성 본문 `accessIPv4`·`accessIPv6`; 설정하지 않으면 키 없음). 수정은 기존 `ServerUpdateOptions.accessIPv4/accessIPv6`

## 4.13.0

- 호환되지 않는 변경: 포크가 추가한 서비스 9개를 원본 openstack4j 관례대로 프로젝트 이름으로 바꿈(별칭 없음). `baremetal()`→`ironic()`, `instanceHa()`→`masakari()`, `reservation()`→`blazar()`, `accelerator()`→`cyborg()`, `rating()`→`cloudkitty()`, `messaging()`→`zaqar()`, `registration()`→`adjutant()`, `optimization()`→`watcher()`, `containerApp()`→`zun()`. 패키지(`org.openstack4j.api|openstack|model.<이름>`), 진입 인터페이스·구현(`IronicService`·`MasakariService`·`BlazarService`·`CyborgService`·`CloudKittyService`·`ZaqarService`·`AdjutantService`·`WatcherService`·`ZunService`), `Apis.get<이름>Service()` 도 함께 바뀜. `ServiceType` 상수·카탈로그 매칭·요청 헤더는 그대로. 대응표와 옮기는 방법은 [MIGRATION.md](MIGRATION.md) 의 `4.12 → 4.13`

## 4.12.0

- 응답을 `ActionResponse` 로 돌려주는 compute 서버 액션·detach, Octavia·neutron-lbaas·FWaaS v1, Manila(legacy), Tacker, Heat stack update·patchUpdate, Swift container delete 가 410~499·501~599 응답(예: 429, 501, 502, 503)을 성공으로 돌려주던 문제를 고침 — 이제 `isSuccess()==false` 이고 `getCode()` 는 응답 status. 본문이 비었거나 JSON 이 아닌 오류는 이전의 `ClientResponseException` 대신 같은 status 의 실패 응답으로 돌려줌(JSON 이 왔지만 매핑되지 않는 409·500 은 기존 fallback, code 409 유지)
- Nova `servers().setMetadata(serverId, metadata)`(`POST /servers/{id}/metadata`, 기존 키 유지 병합; `updateMetadata` 는 이전처럼 PUT 교체), `servers().listVolumeAttachments(serverId)`·`getVolumeAttachment(serverId, volumeId)`, `interfaces().attachToNetwork(serverId, netId, ipAddress)`(`net_id`·`fixed_ips`), `serverGroups().list(ServerGroupListOptions)`(`all_projects`·`limit`·`offset`)
- Manila `snapshotsExt().list(filters)`·`listDetails(filters)`·`get(id)`, `sharesExt().listShareInstances(filters)`·`getShareInstance(id)` — legacy `shareSnapshots()`·`shareInstances()`(2.6 고정, 필터 없음)와 달리 세션 microversion(꺼져 있으면 2.7). `ShareSnapshotInfo.getUserId()`(2.17+)
- Manila `shareNetworksExt()` — `list(filters)`·`listDetails(filters)`·`get(id)` 를 세션 microversion(꺼져 있으면 2.7)으로, `ShareNetworkInfo` 는 `share_network_subnets`(2.51)·`status`·`security_service_update_support`(2.63)·`network_allocation_update_support`(2.70). `shareTypesExt()` — `list(filters)`(`is_public=true|false|all`, admin 만 적용)·`get(id)`, `ShareTypeInfo` 는 `share_type_access:is_public`·`description`(2.41)·`is_default`(2.46)·`extra_specs`·`required_extra_specs`. legacy `shareNetworks()`·`shareTypes()` 는 그대로 2.6
- Neutron `subnet().list(filters)`, `agent().list(filters)`. Glance `metadefs().getNamespace(namespace, resourceType)`(`resource_type` 로 property 이름 prefix; 전체 정의 생성은 기존 `MetadefNamespaceOptions.attribute(...)` 로 가능 — javadoc 예시). Magnum `showClustertemplate(id)`. Keystone `serviceEndpoints().list(ServiceListOptions)`(`type`·`name`), `serviceEndpoints().listEndpoints(EndpointListOptions)`(`interface`·`service_id`·`region_id`), `credentials().list(CredentialListOptions)`(`user_id`·`type`)
- Neutron QoS 정책 수정: `NetQosPolicyUpdate` 는 interface 만 있고 구현체·진입점이 없어 객체를 만들 수 없었음 — `Builders.netQosPolicyUpdate()`(`id`·`name`·`description`·`shared`·`isDefault`)와 구현체 `NeutronNetQosPolicyUpdate` 추가, `netQosPolicy().update(...)` 는 값을 설정한 필드만 `PUT /qos/policies/{id}` 로 전송
- Neutron router 응답 필드: `Router.getDescription()`·`getAvailabilityZoneHints()`·`getAvailabilityZones()`·`getHa()`·`getFlavorId()`·`getServiceTypeId()`·`getCreatedAt()`·`getUpdatedAt()`·`getTags()`·`getRevisionNumber()`·`getConntrackHelpers()`, `ExternalGateway.getExternalFixedIps()`. floating IP `getDnsName()`·`getDnsDomain()`·`getPortDetails()`·`getPortForwardings()`. 응답 전용으로 읽기만 하며, 응답에서 읽은 객체를 `create`·`update` 에 넘겨도 이 값들은 보내지 않음(router update 의 `external_gateway_info` 는 이전처럼 `network_id`·`enable_snat` 만)
- Neutron 응답 필드: `Network.getDescription()`, `Port.getDescription()`, `Agent.getConfigurations()`, QoS policy `getCreatedAt()`·`getUpdatedAt()`, network·subnet IP availability `getIpAvailabilityDetails()`(`total_ips_in_subnet`·`total_ips_in_allocation_pool`·`used_ips_in_subnet`·`used_ips_in_allocation_pool`, `BigInteger`; `network-ip-availability-detail` 확장이 없으면 `null`). 요청 본문은 이전과 같음
- Octavia 응답 필드: load balancer·listener·pool·member·health monitor `getCreatedAt()`·`getUpdatedAt()`, listener `getInsertHeaders()`·`getTimeoutClientData()`·`getTimeoutMemberConnect()`·`getTimeoutMemberData()`·`getTimeoutTcpInspect()`, pool `getTlsEnabled()`, member `getOperatingStatus()`·`getProvisioningStatus()`·`getBackup()`·`getMonitorAddress()`·`getMonitorPort()`, health monitor `getName()`·`getOperatingStatus()`·`getProvisioningStatus()`. 응답에서 읽은 객체를 `create` 에 넘겨도 이 값들은 보내지 않음
- Nova quota set·quota class set `getServerGroups()`·`getServerGroupMembers()`(키가 없으면 `null`). Heat resource `getCreationTime()`·`getAttributes()`(resource show 또는 `with_attr` 목록에서만), stack `getDisableRollback()`(stack show). Swift `SwiftContainer.getLastModified()`(컨테이너 목록 응답)
- Heat `resources().show()` 가 응답의 `resource` 루트를 벗겨 읽음(이전에는 `getResourceName()` 등 모든 getter 가 `null`). `list()` 는 이전과 같음

## 4.11.0

- Nova: `ServerCreateBuilder.minCount(Integer)`·`maxCount(Integer)`(`min_count`/`max_count`, 다중 생성; `boot()` 은 첫 서버만 돌려줌), `ServerListOptions.reservationId(String)`. 서버 수정 `ServerUpdateOptions.description(String)`(2.19, microversion 필요)
- Neutron `qos_policy_id` 를 요청에 보냄: `NetworkBuilder`·`NetworkUpdateBuilder`·`PortBuilder` 의 `qosPolicyId(String)`(null = 해제). 응답에서 읽은 값은 이전처럼 다시 보내지 않음. `qos_network_policy_id`, router `project_id`, agent `availability_zone` 은 응답 전용 그대로
- Neutron subnet `description`: `Subnet.getDescription()`, `SubnetBuilder.description(String)`(create·update)
- Cinder `resetState(volumeId, Status)` javadoc: `error_*` 상태는 `setStatus(volumeId, String, …)` 사용
- Octavia pool 수정 빌더 `tlsCiphers`·`tlsVersions`·`caTlsContainerRef`. listener `getLoadBalancers()` 가 응답의 `loadbalancers` 를 읽음(이전에는 항상 `null`; neutron-lbaas `ListenerV2` 도 같음)
- Keystone `roles().listRoleAssignments(RoleAssignmentListOptions)` — `scope.domain.id`·`scope.system`·`user.id`·`group.id`·`role.id`·`inherited_to`·`effective`·`include_names`·`include_subtree`
- Cinder `Volume.getImageMetadata()`(`volume_image_metadata`, 값은 문자열로 변환; 이미지가 없으면 `null`). Neutron `Agent.Type` 에 `LINUX_BRIDGE`·`METERING`·`NIC_SWITCH`·`MACVTAP`·`OFA`·`OVN_CONTROLLER`·`OVN_CONTROLLER_GATEWAY`·`OVN_METADATA`·`OVN_NEUTRON`·`BGP_DYNAMIC_ROUTING`(이전에는 `UNRECOGNIZED`)

## 4.10.0

- Ironic: `drivers().listVendorPassthruMethods(driver)`, `drivers().vendorPassthru(driver, method, args)`(POST, `ActionResponse`), 본문을 돌려주는 `drivers().vendorPassthru(driver, HttpMethod, method, args)`·`nodes().vendorPassthru(node, HttpMethod, method, args)` — GET/POST/PUT/PATCH/DELETE, POST·PUT·PATCH 만 JSON 본문, 빈 본문(비동기 202·204)은 `null`, 객체가 아닌 JSON 결과는 `"return"` 키 아래로. `ports().list(filters)` javadoc 에 `portgroup`(1.24) 필터
- Glance v2 `Image.ImageVisibility` 에 `SHARED`·`COMMUNITY`, `DiskFormat.PLOOP`, `ContainerFormat.COMPRESSED`(이전에는 `UNKNOWN`/`UNRECOGNIZED`)
- Cinder `Volume.Status` 에 `RESERVED`·`MAINTENANCE`·`AWAITING_TRANSFER`·`ERROR_BACKING_UP`·`ERROR_EXTENDING`·`ERROR_MANAGING`·`MANAGING`·`RETYPING`·`EXTENDING`(이전에는 `UNRECOGNIZED`). 오타 상수 `RESERVERD` 는 `@Deprecated` — 응답의 `reserved` 는 이전에도 `RESERVERD` 가 아니라 `UNRECOGNIZED` 였고 이제 `RESERVED`
- Nova `Server.Status.SOFT_DELETED`(이전에는 `UNRECOGNIZED`). simple tenant usage `ServerUsage.getVmState()` — 응답 `state`(vm_state) 원문(`soft-delete`·`building`·`rescued` 등). `getState()` 는 이전처럼 `Server.Status` 로 바꾼 값
- enum 상수가 늘어 `default` 없는 switch 표현식은 컴파일되지 않을 수 있음
- Manila: `Share.Status`·`ShareInstance.Status`·`ShareSnapshot.Status`·`Share.TaskState`·`Share.Protocol` 이 모르는 값이나 대문자 프로토콜(`GLUSTERFS`)에서 예외를 던져 목록 조회 전체가 실패하던 문제를 고침 — 대소문자를 무시하고 모르는 값은 `UNRECOGNIZED`. api-ref·서버 소스의 상태(`ensuring`, `deferred_deleting`, `backup_creating`, `reverting`, `awaiting_transfer` 등), task state(`migration_in_progress`, `data_copying_*` 등), 프로토콜 `CEPHFS`·`MAPRFS`·`LUSTRE`·`WEKAFS` 추가. 요청에 보내는 값(reset state 의 `status`, 생성·manage 의 `share_proto`)은 이전과 같음
- Nova `Migration.Status` 에 `ACCEPTED`·`QUEUED`·`PREPARING`·`RUNNING`·`PRE_MIGRATING`·`POST_MIGRATING`·`COMPLETED`·`CONFIRMING`·`REVERTING`·`REVERTED`·`FAILED`·`CANCELLED` 추가, `pre-migrating` 처럼 하이픈이 든 값도 인식(이전에는 이 값들이 모두 `MIGRATING` 으로 읽힘 — `getStatus() == MIGRATING` 으로 진행 중을 판단하던 코드는 결과가 달라짐). 모르는 값은 이전처럼 `MIGRATING`
- Trove 관리자 API(Trove 2026.1 다음 릴리스부터, 이전 서버는 404): datastore version 의 flavor·volume type 연결 목록/추가/삭제(`troveAdmin().listDatastoreVersionFlavors`·`addDatastoreVersionFlavors`·`removeDatastoreVersionFlavor`, `…VolumeTypes`), configuration parameter 일괄 생성·수정 `updateAllParameters`(`PATCH …/parameters/update_all`, 항목 키 `name`·`restart_required`·`type`·`min`·`max`)·일괄 삭제 `deleteAllParameters`
- Aodh `alarmsExt().capabilities()`(`GET /v2/capabilities`; `telemetry().capabilities()` 는 그대로 Ceilometer 모델), `alarmsExt().metrics(params)`(`GET /v2/metrics`, 평가 결과 카운터, `all_projects=true` 는 admin, 서버 설정이 꺼져 있으면 403 예외)
- Aodh `alarmsExt().deleteQuotas(projectId)`: `DELETE /v2/quotas/{project_id}` 로 보냄(이전 `DELETE /v2/quotas?project_id=`), project id 는 path segment 로 인코딩
- Manila `sharesExt().getInstanceExportLocation(instanceId, exportLocationId)`(2.9, admin, 없으면 `null`)
- Barbican `secretsExt().migrateToSecretStore(secretId, secretStoreId)`(`OpenStack-API-Version: key-manager 1.3`, 다중 백엔드, Barbican 2026.1 다음 릴리스부터), `SecretStore.getSecretStoreId()`(default; `secret_store_id` 또는 `secret_store_ref` 마지막 segment)
- Designate `quotas().get()`: 토큰 project 의 quotas(`GET /v2/quotas`)
- Nova `hypervisors().listSummary()`·`listSummary(HypervisorListOptions)`: `GET /os-hypervisors` 요약 목록(`list()` 는 그대로 `/detail`)
- Nova `Service.isForcedDown()`(`forced_down`, 2.11+, `Boolean`). `getForcedDown()` 은 이전처럼 `"true"`/`"false"` 문자열
- Keystone `roles().listRoleAssignments(projectId, includeNames)` — `include_names=true` 로 이름도 받음. `RoleAssignment.getRoleName()`·`getUserName()`·`getGroupName()`·`getProjectName()`·`getDomainName()`(scope 의 domain)
- Nova `OS-DCF:diskConfig`: `ServerCreateBuilder.diskConfig(DiskConfig)`, `servers().resize(serverId, flavorId, DiskConfig)`, `RebuildRequest.diskConfig(DiskConfig)`(`AUTO`/`MANUAL`, 기존 `Server.DiskConfig`)
- Neutron 응답 필드: `Network.getQosPolicyId()`, `Port.getQosPolicyId()`·`getQosNetworkPolicyId()`, `Router.getProjectId()`, `Agent.getAvailabilityZone()`. Octavia: pool `getCaTlsContainerRef()`·`getTlsCiphers()`·`getTlsVersions()`·`getLoadBalancers()`·`getOperatingStatus()`·`getProvisioningStatus()`, listener `getProvisioningStatus()`·`getOperatingStatus()`, member `getName()`, load balancer stats `getRequestErrors()`. 응답 전용 필드는 생성·수정 본문에 들어가지 않음. pool 생성 빌더 `tlsCiphers`·`tlsVersions`·`caTlsContainerRef`, member 생성 빌더 `name`
- Manila `sharesExt().list(filters)`·`listDetails(filters)`·`get(id)` — legacy `shares()` 와 달리 세션 microversion(꺼져 있으면 2.7)으로 `ShareInfo` 를 돌려줌. `snapshotsExt().grantAccess(snapshotId, accessType, accessTo)`·`revokeAccess(snapshotId, accessId)`·`listAccess(snapshotId)`(2.32, mount 가능한 snapshot). `securityServicesExt()` — 세션 microversion(최소 2.44)의 security service create/update/get/listDetails 와 `SecurityServiceOptions.ou(...)`, `SecurityService.getOu()`(legacy `securityServices()` 는 2.6 그대로라 응답에 `ou` 가 없음)
- Cinder `schedulerStatsPools().poolsDetail()`: 드라이버가 용량을 `"infinite"`·`"unknown"` 같은 문자열로 보고하면 목록 전체가 예외로 실패하던 문제를 고침(`total_capacity_gb`, `free_capacity_gb`, `provisioned_capacity_gb`, `allocated_capacity_gb`, `total_volumes`, `reserved_percentage`). 숫자가 아닌 문자열과 범위를 넘는 문자열은 `null`, `"1230.75"`·`"1e3"` 같은 소수·지수 문자열은 반올림한 정수(이전에는 모두 예외). JSON 숫자(소수는 절삭), 정수 문자열(`"100"`, 앞뒤 공백 허용), 빈 문자열·`null`(`null`)은 이전과 같음
- Heat `templates().validate(template, TemplateValidateOptions)` — 서버 응답(`Parameters`·`ParameterGroups` 등)을 `Map` 으로 돌려주고, `show_nested`·`ignore_errors` 지정, 잘못된 템플릿(400)은 예외. `TemplateBuilder.environment`·`environmentFiles`·`files`·`parameters`(기존 `validateTemplate` 에도 전송). `resourceTypes().listWithDescription(filters)` — 이름 → 설명
- Neutron `floatingIps().associateToPort(fipId, portId, fixedIpAddress)` — 여러 fixed IP 를 가진 port 의 특정 주소에 연결(`fixed_ip_address`)
- Glance v2 `imagesV2().download(imageId)` → `InputStream`(호출자가 닫음; 404 는 `null`, 204 는 빈 스트림, 그 밖의 오류는 예외). httpclient·okhttp connector 는 스트리밍, http-connector 는 본문 전체를 메모리에 받음. httpclient connector 는 끝까지 읽기 전에 닫으면 남은 본문을 끝까지 읽은 뒤 연결을 돌려줌(okhttp 는 즉시 끊음)

- Heat `templates().validateTemplate(...)`·`validateTemplateJSON`·`validateTemplateByURL`: 서버의 정상 응답(JSON 객체)을 문자열로 읽으려다 실패해 유효한 템플릿도 `isValid()==false` 로 돌려주던 문제를 고침
## 4.9.1

- httpclient connector: httpclient5 5.4 미만(예: 애플리케이션이 5.3.x 로 고정)에서 SSL 검증을 끄거나 `SSLContext`·`HostnameVerifier` 를 지정하면 `NoClassDefFoundError: TlsSocketStrategy` 로 실패하던 문제를 고침(5.4 미만이면 `SSLConnectionSocketFactory` 사용)
- httpclient connector(httpclient5 5.4+): `withSSLVerificationDisabled()`·`withHostnameVerifier(...)` 에서도 JSSE 기본 호스트명 검사가 함께 돌아 인증서 이름이 맞지 않으면 `No subject alternative names present` 로 거부되던 문제를 고침(지정한 verifier 만 검사, `HostnameVerificationPolicy.CLIENT`)

## 4.9.0

- README·README.ko·connectors/README: Gradle(Kotlin/Groovy DSL) 설치 예제 추가, 설치 예제 버전을 4.9.0 으로 갱신
- Masakari: catalog endpoint 에 버전이 없으면(`http://host:15868`) `/v1` 을 붙임(이전에는 version 문서를 받아 `Root name ('choices')` 예외). 버전·project 가 있는 endpoint(`/v1/<project>`)는 그대로
- Mistral workflow·action·workbook 정의 생성과 code source 생성·수정·검증: `Accept: application/json, text/plain` 로 보냄(httpclient·http-connector 에서 406). 정의 스트림은 미리 읽어 길이를 정해 보내며(chunked 본문 거부 대응) 닫지 않음
- Mistral workflow execution·action execution·task execution·cron trigger 요청이 `workflowName`/`taskExecutionId` 등 camelCase 키를 snake_case 키와 함께 보내던 문제(서버 400 "Unknown attribute")를 고침. `WorkflowExecution.getTaskExecutionId()`·`TaskExecution.getEnvironment()`·`CronTrigger.getRemainingExecutionsCount()` 가 응답 값을 읽음(이전에는 항상 null)
- Mistral 응답의 `input`/`output`/`params`/`published`/`runtime_context`/`env`/`workflow_input`/`workflow_params`/`variables` 가 JSON 문자열이어도 Map 으로 읽음(`JsonStringToMapDeserializer`; 객체가 아닌 값이나 깨진 JSON 은 null)
- 테스트: `BarbicanLiveTests`, `DesignateLiveTests`, `MistralLiveTests`, `InstanceHaLiveTests`(서비스가 catalog 에 없으면 skip, admin 전용 단계는 403 이면 skip; `OS_COMPUTE_HOST`·`OS_DNS_ZONE_SUFFIX` 선택). 개발용 kolla 2025.1 에서 세 connector 모두 실패 0 — skip 은 Barbican project quota(403, key-manager 전용 role)·secret stores(404, 다중 백엔드 꺼짐), Mistral cron trigger(서버의 Keystone trust 생성 500)

## 4.8.0

- 문서: README 에 404 처리 규칙(단건 get 은 `null`, 목록·생성·수정·하위 속성 조회는 예외, `ActionResponse` 는 실패 응답), Neutron stadium options 의 create 전용 세터 표시(VPNaaS·TaaS·SFC·BGP·BGPVPN), Heat 확장 인터페이스의 404 동작, Barbican consumers·preferred store, Trove backup·SSL, Mistral code source scope·dynamic action·members, Masakari notification 1.1, Cyborg service token, Adjutant delegate API, okhttp 로깅 시 본문·토큰 노출 경고
- `FirewallPolicyV2ServiceImpl` 의 개별 `ObjectMapper` 를 `ObjectMapperSingleton` 으로(insertRule·removeRule 이 돌려주는 객체의 `getAttributes()` 에는 값이 null 인 속성이 빠짐), Octavia listener·Heat stack 서비스 import 정리
- 내부: 쓰이지 않던 `BaseBaremetalServices.requireMicroVersion` 삭제
- README·connectors/README 의 설치 예제 버전을 4.7.0 으로 갱신
- Aodh `alarmsExt().history(alarmId, conditions, params)`: 여러 조건을 반복 `q.field`/`q.op`/`q.value`(/`q.type`) 로 전송
- Mistral `listTaskExecutions(taskExecutionId, filters)`, Blazar `hosts().listProperties(detail, all)`(`all=True` 로 private 속성 포함, admin), Masakari `HostOptions.type()`·`controlAttributes()`(host 수정 시)
- Manila: catalog endpoint 가 `/v1/<project>/…` 처럼 project 뒤에 경로가 더 있어도 v2 로 바꿈(이전에는 v1 그대로)
- Glance `versions()`: `v2.17-beta` 처럼 숫자 아닌 부분이 있는 version id 를 앞자리 숫자로 비교(이전에는 `NumberFormatException`)

## 4.7.0

- Zaqar `ping()`: 2xx 면 `true`, 그 밖의 상태(503 등)나 연결 실패면 `false`(이전에는 5xx 에서 예외). 인증 실패는 예외로 전달
- `executeWithResponse()` 로 보내는 요청에도 `User-Agent: OpenStack4j / OpenStack Client`(이전에는 connector 기본값). 세션 헤더의 `User-Agent` 는 `execute()` 경로와 마찬가지로 덮어씀
- `ServiceType` 별칭: catalog type `admin-logic`, `data-processing`, `container-infrastructure-management`·`container-infra`, `shared-file-system`, `block-storage`, `resource-optimization`, `message`, `alarm` 도 인식(`getType()` 은 그대로), `ServiceType.getAliases()`
- Keystone v2 catalog: 서비스 이름이 없을 때의 type fallback 이 그 type 을 다른 서비스로 등록한 항목(Zun 의 `container`)을 고르지 않음
- 식별자 경로 인코딩: Ironic, Tacker SOL, Barbican, Masakari, Blazar, Trove, Manila, Designate, Heat·Octavia·Glance·Neutron 확장, Zaqar, Watcher, CloudKitty, Zun, Aodh 확장, Keystone endpoint filter, Adjutant, Cyborg, Mistral·Magnum 확장의 id 를 한 path segment 로 percent 인코딩(UTF-8). `.`·`..`·`%2F` 도 거부

## 4.6.0

- Glance v2 누락 API 59 개: `imagesV2().versions()`(root `/versions`, `supports()`), `info()`(import methods, stores, stores detail, usage), interoperable image import(`stage`, `importImage`: glance-direct/web-download/copy-image/glance-download), `listLocations`/`addLocation`, `listTasks`, `deleteFromStore`, `cache()`(list/queue/delete/clear/clean/prune), `schemas()`(16), `metadefs()`(namespaces, resource types, objects, properties, tags)
- Octavia 누락 API 47 개: `octavia().l7Policies()`(rules 포함), `flavors()`, `flavorProfiles()`, `availabilityZones()`, `availabilityZoneProfiles()`, `providers()`(capabilities), `quotas()`(응답의 `load_balancer`/`health_monitor` 키와 list 의 옛 철자 모두 읽음), `amphorae()`, `listenerV2().stats`, `loadBalancerV2().failover`, `lbPoolV2().updateMembers`(additive_only)
- Heat 누락 API 31 개: `heat().info()`(build info, services), `templateVersions()`, `resourceTypes()`, `softwareDeployments()`, `stacks()` 의 delete(name)·environment·export·files·outputs·patchUpdate·suspend/resume/check/cancelUpdate/cancelWithoutRollback·snapshots·preview, `events().list(stackName)`, `softwareConfig().list()`
- Ironic(bare metal v1) 신규: `os.baremetal()` — opt-in microversion(`microVersions()`, 1.1~1.107), `nodes()`(CRUD·JSON Patch·상태·power/provision/RAID/boot mode/secure boot·console·boot device·NMI·validate·maintenance·traits·VIF), `ports()`, `portgroups()`, `chassis()`, `drivers()`, `allocations()`, `deployTemplates()`, `runbooks()`, `inspectionRules()`, `volumeConnectors()`, `volumeTargets()`, `conductors()`(+shards), node BIOS/firmware/history/inventory/children/virtual media/indicators/vendor passthru; `ServiceType.BAREMETAL`
- Designate(DNS v2) 누락 API: zones 필터·abandon·xfr·pool move, recordsets 필터, `zoneFiles()`(export/import), `zoneShares()`, `zoneTransfers()`, `tlds()`, `tsigKeys()`, `blacklists()`, `pools()`, `quotas()`, `serviceStatuses()`, `info().limits()`, `reverseFloatingIps()`
- httpclient connector: 호출자가 준 `Accept` 헤더가 기본값을 대체
- http-connector: 기본 `Accept` 가 `application/json` (이전 `application/json; charset=utf-8` 은 Octavia 등 pecan 서비스에서 406)
- Tacker ETSI NFV-SOL: `tacker().vnfPackages()`(vnfpkgm v1), `vnfLcm()`(vnflcm v2)·`vnfLcmV1()`, `vnfFaults()`(vnffm v1), `vnfPerformance()`(vnfpm v2) — `Version` 헤더 자동, LCM 작업은 op occ id 반환, SOL 013 problem detail 을 예외 메시지로; `vim().update`
- Zun(application container v1) 신규: `os.containerApp()` — containers(actions, exec, logs, archive, commit, network, security group), images, hosts, services, capsules, quotas, quota classes, availability zones, networks, registries; 기능별 `container` microversion 자동, `useApiVersion`; `ServiceType.CONTAINER_APP`(catalog type `container`, 이름 `zun`)
- Keystone v3 catalog 해석: 알려진 서비스 이름이 type 보다 우선(`ServiceType.forCatalogEntry`) — Zun 과 Magnum 이 함께 있는 클라우드에서 `os.magnum()` 이 Zun 으로 가던 문제
- Watcher(resource optimization v1) 신규: `os.optimization()` — audit templates, audits, action plans(start), actions(skip, 1.5), goals, strategies(state), scoring engines, services, data model(1.3), webhooks(1.4); 기능별 `infra-optim` microversion 자동; `ServiceType.OPTIMIZATION`(catalog type `infra-optim`, 이름 `watcher`), `useApiVersion` 으로 버전 opt-in
- Adjutant(registration v1) 신규: `os.registration()` — tasks(approve/update/cancel), tokens(reissue/submit/purge), notifications(acknowledge), project users·roles·invite, password reset, email update, sign-up, quotas; `ServiceType.REGISTRATION`(catalog type `registration`, 이름 `adjutant`)
- Zaqar(messaging v2) 신규: `os.messaging()` — queues(share, purge, stats), messages, claims, subscriptions(confirm), pools, flavors, ping/health, `Client-ID` 헤더; `ServiceType.MESSAGING`
- CloudKitty(rating v2) 신규: `os.rating()` — dataframes, rating modules, scopes, summary, reprocessing; Cyborg(accelerator v2) 신규: `os.accelerator()` — ARQs, device profiles, devices(enable/disable), deployables(program), attributes; `ServiceType.RATING`, `ACCELERATOR`
- Blazar(reservation v1) 신규: `os.reservation()` — leases, 예약 host pool(allocations, properties), floating IP pool; `ServiceType.RESERVATION`
- Masakari(instance HA v1) 신규: `os.instanceHa()` — segments, segment hosts, notifications, vmoves; `ServiceType.INSTANCE_HA`
- Swift `info()`·`listEndpoints`, Aodh `alarmsExt()`(history, state, complex query, quotas), Magnum `extensions()`(cluster resize/upgrade, CA certificate by type, quotas, stats), Mistral `workflow().extensions()`(validation, code sources, dynamic actions, event triggers, sub-executions, report, members)
- Trove(database v1.0) 누락 API: instance detail·수정(이름, configuration, datastore upgrade, replica 분리, access)·동작(restart, resize, promote, eject, reset status)·backups·configuration 기본값·logs·SSL·root, backups, backup strategies, configuration groups, datastore version parameters·limits, 관리자 API(mgmt instances·동작·root 이력, datastore versions, parameters, quotas)
- Barbican(key manager v1) 누락 API: secret·container read ACL, secret payload 저장·조회, 사용자 metadata, secret consumers(API 1.1)·container consumers, container secrets 추가/제거, orders, quotas(실효·project), secret stores(preferred, global default)
- Neutron stadium 프로젝트: VPNaaS(VPN services, IKE/IPsec policies, IPsec site connections, endpoint groups), FWaaS v2(firewall groups, policies(insert/remove rule), rules), BGP dynamic routing(speakers, peers, dragent 스케줄링), BGPVPN(+network/router/port associations), TaaS(tap services/flows/mirrors), SFC service graphs
- Manila(shared file systems v2): opt-in microversion `os.share().microVersions()`(2.0~2.99, 기존 메서드는 2.6 고정) 과 2.7+ API — messages, AZ·services(ensure-shares)·quota sets/classes·type access 새 경로, export locations(+metadata), instances, manage/unmanage, revert, soft delete/restore, access rules(+metadata), share migration, snapshot metadata·manage·instances, replicas(+export locations, metadata), share groups·group snapshots·group types, share network subnets(+metadata), share server manage·migration·details, security service update/check, backups, transfers, resource locks, QoS types
- 오류 메시지: `error_message` 가 JSON 문서 문자열인 응답(Ironic, Magnum)은 그 `faultstring` 을, 최상위 `message` 만 있는 응답(Designate)은 그 `message` 를 `ActionResponse.getFault()`·예외 메시지로 쓴다(이전에는 JSON 원문 또는 상태 줄)
- 공용 기반 `BaseOctaviaExtService`·`OctaviaAttributes`(내부/옵션)
- 공용 기반 `BaseImageExtService`(내부, 404 전달), `ImageAttributes`(설정한 필드만 보내는 옵션 기반)
- 테스트: `ImageExtensionsLiveTests`, `OctaviaExtensionsLiveTests`, `HeatExtensionsLiveTests`(`OS_AUTH_URL`·`OS_PROJECT_NAME` 과 `OS_TOKEN` 또는 `OS_USERNAME`/`OS_PASSWORD` 가 있을 때)

## 4.5.0

- Neutron 본체(in-tree) 확장 API 147 개: `extensions()`, `serviceProviders()`, `autoAllocatedTopology()`, `qosRules()`(rule types, DSCP, minimum bandwidth/packet rate, packet rate limit, alias), `subnetPools()`(prefix ops, onboard), `addressScopes()`, `addressGroups()`, `rbacPolicies()`, `defaultSecurityGroupRules()`, `securityGroupDefaultStatefulness()`, `segments()`, `networkSegmentRanges()`, `localIps()`, `ndpProxies()`, `serviceFlavors()`, `serviceProfiles()`, `metering()`, `logging()`
- 기존 서비스 보강: router(extra routes, external gateways, conntrack helpers, l3 agents), agent(dhcp/l3 스케줄링, 삭제), port(bindings), quotas(default, details), floating IP pools, port forwarding update; `Router.getExternalGateways()`, `NetQosPolicy.getId()`
- 공용 기반 `BaseNeutronExtService`(내부), `NeutronAttributes`(설정한 필드만 보내는 옵션 기반)
- 테스트: `NetworkingExtensionsLiveTests`(개발용 Neutron/OVN 에서 8 통과, extraroute-atomic 미지원으로 1 skip)

## 4.4.0

- 인증: application credential(id 또는 name+user), TOTP(`passcode`, password+TOTP MFA), `scopeToSystem()`, `scopeToTrust()`; 토큰 `getSystem()`/`getApplicationCredential()`/`getTrust()`; application credential 세션의 재인증; trust/system scope 토큰의 세션 컨텍스트 NPE 수정
- 모델 필드: user options/password_expires_at/federated, project is_domain, domain tags, role description; `UserListOptions`, `ProjectListOptions`(tags, tags-any, not-tags, not-tags-any)
- 새 서비스: `applicationCredentials()`, `trusts()`, `endpointFilter()`, `endpointPolicies()`, `limits()`/`registeredLimits()`(unified limits), `federation()`(IdP·protocol·mapping·service provider, SAML2 metadata/assertion/ECP, federated token), `oauth1()`(RFC 5849 HMAC-SHA1 서명), `oauth2()`(client credentials), `revocationEvents()`, `systemRoles()`
- 기존 서비스 보강: users access rules, project tags, `tokens().getSystemScopes()`, OS-INHERIT 14개, implied roles·role inferences, domain configuration 13개
- 테스트: `IdentityExtensionsLiveTests`(개발용 Keystone 3.14 에서 9/9, `OS_TOKEN` 또는 password)

## 4.3.0

- 공용 microversion 프레임워크: `MicroVersionSupport`(내부), 공개 `MicroVersionService<V>`/`MicroVersionInfo`. compute 는 내부만 위임(공개 API 불변)
- Cinder v3 microversion 선택적 지원: `os.blockStorage().microVersions()` 의 `negotiate()`/`use()`/`clear()`, 3.0~3.71. 기본값은 꺼짐(요청 불변)
- 레거시 호출 보호: `bootable` 을 설정한 볼륨 생성은 3.52, `force=false` 스냅샷 생성은 3.65 로 전송
- 응답 모델 필드: volume(user_id, updated_at, group_id 3.13, provider_id 3.21, shared_targets 3.48/3.69, service_uuid 3.48, cluster_name 3.61, volume_type_id 3.63, encryption_key_id 3.64, consumes_quota 3.65 등), snapshot(3.14/3.41/3.65), backup(3.18/3.43/3.56/3.64), type(description/is_public/qos_specs_id), transfer(3.55/3.57), service(3.7/3.26/3.49), quota(backups/backup_gigabytes/per_volume_gigabytes/groups)
- 목록 옵션 `VolumeListOptions`/`SnapshotListOptions`/`BackupListOptions`(3.4/3.10/3.22/3.34/3.45/3.60/3.65), `volumes().summary()`(3.12), `update(VolumeUpdateOptions)`
- 생성 옵션: volume `groupId`(3.13)/`backupId`(3.47)/`imageId`/`consistencyGroupId`/`schedulerHints`, backup `metadata`(3.43)/`availabilityZone`(3.51), upload image `visibility`/`protected`(3.1)
- volume 액션: metadata CRUD, image metadata, revert(3.40), reimage(3.68), extend completion(3.71), retype, migrate(host/cluster 3.16), migration completion, unmanage, reserve/unreserve, begin/roll detaching, initialize/terminate connection, reset status
- snapshots: metadata CRUD, reset/force-delete/update status, unmanage; backups: update(3.9, metadata 3.43), export/import record, force-delete, reset status
- 새 서비스: `attachments()`(3.27; complete 3.44, mode 3.54), `messages()`(3.3), `volumeTypes()`(extra specs, access, encryption, default), `defaultTypes()`(3.62), `qosSpecs()`, `groups()`(3.13; replication 3.38), `groupTypes()`(3.11), `groupSnapshots()`(3.14), `clusters()`(3.7), `workers()`(3.24), `hosts()`, `capabilities()`, `resourceFilters()`(3.33), `extensions()`, `volumeTransfers()`(3.55), `manageableVolumes()`/`manageableSnapshots()`(3.8)
- `services()` 액션(enable/disable/disable-log-reason/freeze/thaw/failover_host/failover 3.26/get-log·set-log 3.32), `getLimits(projectId)`(3.39), quota classes, pools 옵션(3.28/3.35), `Builders.volumeTypeEncryption()`
- 테스트: `AbstractTest.adjustTokenJson` hook, `BlockStorageLiveTests`(개발용 Cinder 3.71 에서 세 connector 통과)

## 4.2.0

- Nova microversion 선택적 지원: `os.compute().microVersions()` 의 `negotiate()`/`use()`/`clear()`, 2.1~2.104. 기본값은 꺼짐(요청 불변)
- Nova 가 제거한 API 를 쓰는 기존 메서드에 상한 적용(프록시 API 2.35, os-hosts 2.42, VNC 콘솔 2.5, diagnostics 2.47, 서비스 enable/disable 2.52, 공개키 없는 키페어 2.91, 하이퍼바이저 통계 2.87, attachVolume 2.100, 플레이버 생성 2.101 등)
- 서버 응답 필드(2.3~2.100), 2.47 내장 flavor(`getFlavorSummary()`), 2.98 image properties, 2.89 볼륨 attachment 필드
- 서버 생성 옵션(tags 2.52, trusted certs 2.63, hostname 2.90, description 2.19, networks auto/none 2.37, 네트워크·BDM tag 2.42, volume_type 2.67)과 `ServerListOptions`(2.26/2.66/2.73/2.83 필터)
- 서버 액션: lock 사유(2.73), migrate host(2.56), live-migrate(2.25/2.30), evacuate(2.29), rebuild(2.54/2.57/2.63/2.90), unshelve(2.77/2.91), rescue, `createBackup` 이미지 id(2.45)
- 서버 하위 리소스: topology(2.78), ips, remote-consoles(2.6/2.8/2.99), 표준 diagnostics(2.48), 서버 마이그레이션(2.22~2.24), shares(2.97), 비동기 볼륨 연결(2.101), pinned AZ 수정(2.104)
- 하이퍼바이저·서비스·집계·quota·키페어·서버 그룹 보강(2.2/2.10/2.33/2.35/2.53/2.64/2.81), `MigrationListOptions`(2.59/2.66/2.80)
- 새 서비스: `serverExternalEvents()`, `assistedVolumeSnapshots()`, `consoleAuthTokens()`, `instanceUsageAuditLogs()`
- 공용 `MicroVersionException` 추가, `PlacementMicroVersionException` 이 이를 상속

## 4.1.0

- Placement API 전체 지원 (`os.placement().providers()/inventories()/resourceClasses()/traits()/aggregates()/allocations()/allocationCandidates()/usages()/reshaper()/versions()`), microversion 1.28~1.39 자동 협상과 `useMicroVersion` 고정
- Placement 오류를 `PlacementException`/`PlacementConcurrentUpdateException` 으로 매핑, `Placement.retryOnConcurrentUpdate` 도우미
- `usages().capacity()` 로 provider 별 자원 용량·사용량·여유량 계산
- 기존 `placement().resourceProviders()` 는 변경 없음

## 4.0.0 (seogineer fork)

첫 후속 포크 릴리스. 이전 방법은 MIGRATION.md 참고.

- BREAKING: groupId `io.github.seogineer`, JDK 17 이상 필요
- BREAKING: jersey2, resteasy connector 제거
- BREAKING: httpclient connector 가 Apache HttpClient 5 사용
- BREAKING: `openstack4j`(distribution) 가 core 클래스를 합치지 않고 core + httpclient 를 의존성으로 가짐
- http-connector 를 JDK HttpClient 로 재구현 (JDK 17+ 에서 PATCH 동작)
- okhttp connector 를 OkHttp 4.12 로 갱신, `Config.withSSLContext` 가 JDK 9+ 에서 예외를 던지던 문제 수정
- 서버가 닫은 keep-alive 연결 때문에 다음 요청이 실패하던 문제 수정 (httpclient: 재사용 전 연결 검증, http-connector: 1회 재시도)
- Jackson 2.22, Guava 33, SnakeYAML 2.7, SLF4J 2.0, json-patch 1.13 으로 갱신
- POM 라이선스 표기를 Apache 2.0 으로 수정
- Maven Central 배포를 Central Portal 로 전환, CI 를 JDK 17/21/25 와 Spring Boot 3 스모크 테스트로 확장

# Change Log

**Starting with 3.3, changelog has moved to [Releases page](https://github.com/openstack4j/openstack4j/releases)**

## Old releases

### 3.2.0 (Latest / Stable)

- Implement listCachedImages() for Glance V2 Images #1226
- Make all keystone v3 services (ProjectService, RoleService,..) work #1222
- Add support for “tags” of project which introduced in KeyStone v3.9 #1219
- Solves the issue #1198: "Identity service not working with OS4j". #1199
- neutron attach and detach network to agent dhcp #1082
- aodh-gnocchi alarm support #1130
- Fix for issue #979: Disable Gateway problem #1149
- Fix for issue #1124:openstack4j mistaken heat-cfn service as heat ser… #1142
- Heat service, adding support for stack abandon and adopt #1136
- Alarm test case fix #1209
- aodh-gnocchi alarm  support #1134
- Consider the SSLContext of an HttpRequest's Config object when using the Resteasy connector #1162
- Fix issue #1165. #1166
- Make sure the number of okhttp CLOSE_WAIT connections is always manageable #1151
- add loadbalancer_id to LbPoolV2Builder #1143
- Added SFC Service, all calls. #1141
- Better format used in toString method #1135
- Fix JSON deserialize bug cause by 'sessionPersistence' is abstract type #1127
- Add octavia error msg to ActionResponse #1140
- add vip_network_id and vip_port_id for lb post #1133
- Heat, add support for stack abandon and adopt #1135
- pull master #14
- aodh gnocchi driver support #13
- merge #12
- Fix parsing error when Glance V2 image contains optional locations #1096
- Add cascade delete load balancer, it will delete all child objects of… #1120
- Adding device_owner and device_id support for Port #1119
- add detach method to blockstorage api #1106
- merge #11
- Fix octavia pool update session_persistence with value "null" #1099
- Update volume bootable status #1098
- [issue 1094] Fix NPEs caused by okhttp HttpExecutorServiceImpl #1095
- add rescue server status #1100
- fix(secret): fix wrong representation of Secret values & add payload #1088
- Switch to standalone snakeyaml #1092
- Support Availability zones API in Neutron. #1086

### 3.1.0

- Issue : #[1070](https://github.com/ContainX/openstack4j/issues/1070) #1072
- fix  Firewall policy param cannot be updated #1074
- Added API for Octavia #1081
- Feature/barbican secret #1080
- Support multiattach property in volume #1079
- Wrong return type of disable/enable service actions #1076
- Fix in ServiceTypeEnum #1078
- Allow identity V3 to lookup service by name #1077
- Update javadoc for BlockDeviceMappingBuilder #1075
- Allow value to be object type in ServiceConfig #1061
- fix unscoped token authentication #1066
- Fix ETag header to match documented name: 'Etag' #1062
- Added a new method createSnapshot() to invoke create image action API with metadata properties #1056
- Adding limit to SampleCriteria for Ceilometer APIs #1052
- Update builder to set old deprecated fields to support volume creation (preserving name and description) for cinder API V1 #1058
- Mistral: add workflow environment and cron trigger endpoint #1055
- 928 ceilometer statistics date parsing #1049
- Renamed CinderVolume properties to be compatible with block storage API v2, fixed broken VolumeTests #1046
- Mistral: add task and action execution endpoints #1048
- Mistral: adding workflow executions endpoint #1043
- Mistral: implement endpoints for action definitions and workbook definitions #1039
- Mistral client: workflow definitions #1009
- Added missing fields in Magnum bay #1034
- Fix cpu info in hypervisor #1028
- Fix cinder volume snapshot #1031
- Add additional properties of the availability zone hint for the network. #1030
- merge #10
- Fix NeutronExtraDhcpOptCreate #1029
- Fix UntrustedSSL SSLVerificationDisabled may cause NullPointerException #1026
- merge #8
- Add http headers for supporting keystone tokenless #1002
- Api for glance image cache, list cached #1020
- update guava version to 20.0 #1021
- Override equal and hashcode method of some Neutron classes #1015
- cherry-picking #932 #1017
- 3.0.4 release #999
- designate v2 service #1011
- SenlinNodeService: details about physical object that backs the node #1001
- Add additional properties of block device mapping api v2 #989
- Allow Port Creation in Bulk #988
- Allow passing additional properties for Glance V2 #986
- Fix for correcting return result type in Magnum Container APIs #984
- add security group and rules filterable list method #981
- Implement Security Group Update API & Support Enable DHCP #978
- support ipv6 properties in subnet again #976
- support Blockstorage Service List #968
- Allow set ID when creating image #972
- Change date-time format in Sahara API to ISO 8601 #961
- Extended OS4J to support OpenStack Magnum Service APIs #969
- Adding neutron port binding data support. #967
- support ipv6 properties in subnet #964
- Fixing port name list option. #965
- add public host property getter #962
- issue 957: run as non-root user in docker #959
- Issue 944: etag support in os.objectStorage().objects().get() #958
- Fix get console output not working with Resteasy connector (#795) #949
- add missed 'os-vol-host-attr:host' property on CinderVolume #952
- fix domain null pointer exception #947
- added unit test readme #945
- OS4J client for Openstack Glare #926
- add Evacuate Server (evacuate Action) #931
- use Long insead of Integer in class GlanceImage #876
- Bug #913: add SSLContext and HostnameVerifier to hashCode and equals #923
- Issue 903 remove last route #917
- Add api for nova service list #914
- Trove Update #910
- Openstack telemetry aodh support #900
- Kept the portsecurityenabled property as undefined #904

### 3.0.0 

This is a major milestone release which was driven and lead by @auhlig and @dhague. Special thanks for their major contributions and making this release possible.

As a result we have added 2.0-maintenance branch which is the path to EOL for OpenStack4j 2.0.X series.

##### Breaking Changes

* Java 8 as minimum - therefore dropping support for Jersey2-jdk16 connector
* Upgraded Jackson to 2.7.3
* SLF4j 1.7.21 as sole logging implementation

##### Misc
* Introduced Groovy tests written in Groovy using Betamax to record and replay client-server communication
* Clean split of the implementation by Identity version:
* Package names reflect different  versions (*.identity.v2.* and *.identity.v3.* )
* Instead of the old version-mixed OSClient a OSClientV2 for only Identity V2 API and OSClientV3 for only Identity V3 API are available
* Same refactoring for the OSClientSession: introducing new OSClientSessionV2 and OSClientV3

### 2.20

This marks the last of the 2.X OpenStack4j versioning scheme.  Going forward only critical or specific pull requests will justify future release.  It is strongly encourage to consider moving to OpenStack4j 3.0.X which offers the full Identity V3 Support.

### 2.0.9

##### Enhancements/Improvements

* Issue #503 - domain scoped authentication with tests - Thank you - @auhlig  

##### Fixes

* Issue #454 - Tenant and user id not in Volume - Thank you - @iviireczech 



### 2.0.8

##### Enhancements/Improvements

* Issue #492 - Telemetry Events API - Thank you - @iviireczech  
* Issue #500 - Use Enums instead of String for sourceType and destinationType in block mappings

##### Fixes

* Issue #489 - Race Condition in DefaultEndpointURLResolver - Thank you - @rvesselinov
* Issue #501 - Avoid using printStackTrace() for exception logging

### 2.0.7 

##### Enhancements/Improvements

* Issue #479 - Support for Identity V3 - Thank you - @auhlig 
* Issue #474 - NetQuotaService does not accept/return security_group and security_group_rule quota - Thank you @abareghi
* Issue #390 - Support for newest Service Versions

##### Fixes

* Issue #485 - Not returning sub-directories under a directory in Swift - Thank you - @sbcd90
* Issue #470 - Create (boot) server call fails against DevStack due to optional parameters in JSON payload in the request 
* Issue #458 - java.lang.NullPointerException when getting servers list - Thank you @symcssn 
* Issue #448 - RACKSPACE: Unable to Find Supported Services

### 2.0.6

##### Enhancements/Improvements

* Issue #450 - Make configDrive() accessible from Server Create builder - Thank you - @imclem 

##### Fixes

* Issue #459 - NPE from keystone v3 re-auths - Thank you - @symcssn 
* Issue #446 - DLPayload does not return proper response to allow proper handling - Thank you @symcssn 
* Issue #444 - OSAuthenticator.authenticateV3 does not reauthenticate properly - Thank you @symcssn 

### 2.0.5 

##### Enhancements/Improvements

* Issue #439 - Add query parameters to delete and put options for large objects - Thank you - @frsyuki
* Issue #438 - Add support for RAX API key authentication extension - Thank you - @frsyuki
* Issue #437 - Add support to list available zone list - Thank you - @csm1sh
* Issue #436 - New commands for blockVolume - Thank you - @pompinis
* Issue #431 - Added docker container format - Thank you - @maseev

##### Fixes

* Issue #424 - Create server error through blockDeviceMappingBuilder
* Issue #410 - Create instance boot from image（create a new volume）

### 2.0.4

##### Enhancements/Improvements

* Issue #392 - Allow HttpClient interceptor to allow for custom configuration prior to client creation
* Issue #366 - Identity v3 scoped auth token
* Issue #358 - Create OSClient from auth_token
* Issue #352 - Ability to set Proxy information within OpenStack4j Config
* Issue #350 - Add support to determine if Ceilometer is installed
* Issue #349 - Update LBaaS to use Enums instead of String values
* Issue #348 - Neutron (FwaaS) Firewall Policy API & Test Cases (Completed API)
* Issue #343 - Add filter support when listing Volume and Volume Snapshot
* Issue #340 - Support for Network Extension: Firewall As a Service (FwaaS)
* Issue #337 - Enhancement Request: ability to fetch ALL metadata for objects/containers
* Issue #332 - Refactor HttpClient Connector to use singleton of the Apache HttpClient 

##### Fixes

* Issue #420 - Bug fix for the get_files. The key should be the file name
* Issue #418 - Bugs regarding updating object metadata
* Issue #414 - FlavorServiceImpl.listExtraSpecs NullPointerException
* Issue #413 - ObjectStorageObjectServiceImpl.get(ObjectLocation) throws NPE 
* Issue #412 - httpclient connector leaks connections on failed authentication attempts and eventually hangs
* Issue #411 - [Partial Fix] Connection leak from usage of BaseOpenStackService.Invocation.executeWithResponse()
* Issue #403 - The KeystoneServiceEndpoint miss @JsonRootName("endpoint")
* Issue #401 - NullPointerException from listing operation and authentication operation
* Issue #397 - FloatingIPServiceImpl.create don't need floatingIp.getPortId()
* Issue #394 - HttpClient connection leak when processing Server Errors
* Issue #393 - The FlavorServiceImpl.removeTenantAccess method error
* Issue #391 - FlavorServiceImpl.getSpec /flavors/%s/os-extra_specs/%s/ uri error
* Issue #376 - Deserialization error with HttpURL connector 
* Issue #373 - Connection leak when using HttpClient connector
* Issue #365 - Compute: Add/Remove SecGroup 500 exception not caught.
* Issue #360 - Connection leak when using HttpClient connector
* Issue #357 - ObjectService.list(containerDoesNotExist) throws NullPointerException
* Issue #356 - Requests to Swift hang after 2nd request
* Issue #336 - Exception when deleting an unexisting Glance image
* Issue #333 - Default value set to 0 for NetSecurityGroupRules : port range
* Issue #327 - SwiftAccount account = os.objectStorage().account().get()
* Issue #314 - EofSensorInputStream throws JsonParseException for 404s. Also, inconsistent behavior of how 404s are handled

### 2.0.3

##### Enhancements/Improvements

* Issue #322 - Add MIGRATING to the Server Status Enumeration
* Issue #321 - Option to add headers in requests, esp. 'X-newest' in GET requests in swift
* Issue #316 - Expose error code in ActionResponse
* Issue #308 - Add PENDING_CREATE to Neutron Network State Enumeration
* Issue #294 - NetQuota : updateForTenant support request
* Issue #272 - Quota-Set for Block Storage 
* Issue #267 - Configuring connection pooling feature for underlying client connectors

##### Fixes

* Issue #326 - BlockStorageVolumeBuilder : allow availability_zone to be set
* Issue #329 - Update default quotaSet shows exception
* Issue #325 - Volumes metadata is not set due to wrong parameter name sent from OS4j 
* Issue #323 - Setting external gateway to router in api returns not authorized, but the same is allowed via CLI
* Issue #307 - Unable to catch assign floating IP error
* Issue #295 - Exception while updating quota for tenant
* Issue #292 - CreatePort command not working properly

### 2.0.2

##### Enhancements/Improvements

* Issue #290 - Update OKHttp Connector to version 2.3.0
* Issue #289 - AbsoluteLimit: `maxServerGroups` and `maxServerGroupMembers` are missing
* Issue #284 - Extending ceilometer alarms functionality (thank you @e3ky)
* Issue #278 - Filtering of Attached Interfaces
* Issue #264 - Keystone v3 Authentication for Project Scope
* Issue #258 - Reset VM State support
* Issue #255 - HttpURLConnection connector option (thank you @krishnabrucelee)
* Issue #247 - Support to update Quotas for Tenant and Class
* Issue #233 - Ability to set criteria on Ceilometer Statistics
* Issue #217 - Support to build a shared network (thank you @octupszhang)
* Issue #216 - Telemetry API doesn't support alarms (thank you @e3ky)
* Issue #216 - Add support for Sahara data processing (thank you @ekasitk)
* Issue #208 - Support for LBaaS (Load-balancer as a service) (thank you @liujunpengwork)
* Issue #203 - Support Host aggregates (thank you @liujunpengwork)
* Issue #187 - Support for Volume Transfer
* Issue #183 - Heat: Nested templates (Files & Env) support for a Stack (thank you @magixyu)

##### Fixes

* Issue #286 - Error while downloading the object from container
* Issue #285 - ResetAction not working against a Server
* Issue #282 - Quota set volume & gigabytes is always 0 and instances and do not update
* Issue #281 - NeutronError while detaching interface is not caught
* Issue #277 - Option to clear gateway once set
* Issue #268 - RouterExternal flag missing in NetworkBuilder interface
* Issue #263 - Not closing response when 404 happens
* Issue #262 - Creating a Port by using an existing as a template (cloning) fails
* Issue #261 - Unable to pass SampleCriteria as a parameter in sample() method
* Issue #257 - VM Migration Exception (ActionResponse fault)
* Issue #249 - Unable to capture Create Subnet Error
* Issue #241 - HttpClient Connector: Assign/Remove floating IP to the server throws JsonMappingException
* Issue #237 - Rackspace URL for images are incorrectly determined
* Issue #236 - HP Cloud: Failed to create network port
* Issue #234 - Volumes cannot be used on HP Cloud
* Issue #227 - OSFactory.clientFromAccess(access) doesn't fetch admin scoped tenant/users
* Issue #226 - Creating Network on HP Cloud fails
* Issue #225 - NullPointerException in HttpExecutor when ServiceLoader finds no HttpExecutorService
* Issue #222 - ObjectStorage: file download
* Issue #220 - NetworkType enum doesn't support "vxlan" value
* Issue #211 - NullPointerException: Find Tenant By Name
* Issue #201 - Find a specific Tenant using getByName function raise exception

### 2.0.1

##### Enhancements/Improvements

* Issue #182 - os-availability-zone support
* Issue #177 - Heat: Nested template support - Thanks @magixyu 
* Issue #175 - Implement os-floating-ip-dns resource
* Issue #174 - Neutron: Ability to set DNS Nameserver and Host Route within SubnetBuilder  
* Issue #173 - Ceilometer: Ability to specify 'project' in obtaining samples using SampleCriteria
* Issue #171 - Upload volume to image  
* Issue #169 - Update a neutron network
* Issue #165 - volume migrate and force delete support  
* Issue #164 - Interface attachment support

##### Fixes

* Issue #181 - Can't get VNCConsoleURL using RestEasy connector
* Issue #172 - ClassCastException with HttpClient-2.0.1 connecter while downloading image
* Issue #163  - State vs Status in the NeutronPort
* Issue #161  - Issue with attaching a Volume
* Issue #160 - Adding users to a tenant is not working

### 2.0.0

##### Enhancements/Improvements

* Issue #155 - Add flag to allow for Legacy endpoint handling (has broken some users)
* Issue #154 - Ceilometer - Support query criteria when retrieving samples
* Issue #152 - Add ability to dynamically change Endpoint URL for NAT Firewalls
* Issue #150 - Heat - ability to retreive raw JSON/Yaml template for a Stack
* Issue #145 - Enabled wire logging for HttpClient based connectors
* Issue #128 - Heat - ability to update a Stack
* Issue #125 - Compute - update a server (instance) name
* Issue #120 - Compute - flavor extra spec support for scheduler hints
* Issue #114 - Support for SPICE Html5 console
* PR    #107 - Server group support - Thank you @octupszhang
* Issue #105 - Full server metadata support
* Issue #102 - Support for backup server action
* Issue #101 - Limits for Cinder and Neutron
* Issue #98 - API Support for Object Store (Swift)
* Issue #87 - Software Configuration support for HEAT
* Issue #85 - Support for os-migrations extension
* Issue #83 - Live server migration
* Issue #79 - Support for OKHttp connector
* Issue #77 - Log4j and SLF4j Plugin support
* Issue #71 - Support for other connector choices (Jersey2, Resteasy, HttpClient)
* Issue #70 - Upgrade Jersey from 2.0 to 2.10.1
* Issue #69 - Break out our current connector (Jersey) into a sub-module to offer various connector choices
* Issue #67 - Upgrade Jackson 1 to Jackson 2
* Issue #33 - Ability to specify a custom socket factory and host name verifier

##### Fixes

* Issue #148 - Compute: Creating a keypair without specifying public key does not return auto-created private key
* Issue #147 - API version is not set in service URL when using HTTPS
* Issue #146 - Bad request when using HTTPS
* Issue #142 - Creating a volume from ImageRef returns volume object without populating original reference
* Issue #135 - Deleting Non-existent KeyPair yields: Can not deserialize instance of java.lang.String out of START_OBJECT token
* Issue #134 - JDK 1.6 compatibility support option with Jersey 2 connector
* Issue #131 - Regression: Error adding a floating IP
* Issue #130 - NPE when creating a new Network
* Issue #129 - Unable to add a user to a tenant using RestEasy connector
* Issue #127 - Strange return value for Server.getOsExtendedVolumesAttached
* Issue #117 - SecGroupExtension.Rule.IPProtocol can be null instead of ANY or UNRECOGNIZED
* Issue #116 - Some methods in Service classes return void instead of ActionResponse
* Issue #115 - Method waitForServerStatus throws NPE
* Issue #113 - Return value for deallocateIP is void instead of ActionResponse
* Issue #111 - Writer errors when using the resteasy-connector
* Issue #106 - ActionResponse status is incorrect for addFloatingIP
* Issue #103 - Issue when updating a port in network
* Issue #97 - Yaml based template ignored in Stack creation
* Issue #95 - Easy determination within an Image to determine if it's a snapshot of a volume
* Issue #93 - Error listing images (Error reading entity from input stream)
* Issue #92 - Problems in deserializing an object (Heat Stack)
* Issue #91 - Implementation of the method "getHosts()" in the class availabilityZoneList
* Issue #90 - Volume Status "downloading" not recognized
* Issue #75 - NPE in NeutronNetwork
* Issue #20 - Glance - creating a large image throws out of memory error

### 1.0.2

##### Enhancements/Improvements

* Heat Orchestration Support
* Issue #65 - Instance rebuild with options support
* Issue #56 - Set userdata when creating a server
* Issue #34, Issue #27 - Support for HP Cloud / Identity V3 authentication
* Issue #45 - Seamless retry/auto-renew support when a token has expired. Will re-execute original request after renewal
* Issue #15 - Ability to specify a Region to call against
* Issue #26 - Ability to set Availibility Zone to a Server
* Issue #19 - Boot and Wait for Server to become ACTIVE based upon max wait time
 

##### Fixes
* Issue #58 - Server status "SHUTOFF" showing as UNRECOGNIZED enum value on query
* Issue #50 - List of SecurityGroupRule returns null
* Issue #49 - Listing of servers error in some environments
* Issue #18 - Network Facing Perspectives to determine endpoint resolution
* Issue #5, #47 PR - Availability Zones listing

### 1.0.1

* Block Storage (Cinder) support
* Floating IP/Pools support in Compute
* VNC and Console Output support in Compute -> Servers
* Personality support on Compute -> Server -> Create
* Security Group & Rules in Compute
* Keypair support
* Floating IP in Network
* Security Groups & Rules in Network
* Telemetry (Ceilometer) support

### 1.0.0

* Initial public release
