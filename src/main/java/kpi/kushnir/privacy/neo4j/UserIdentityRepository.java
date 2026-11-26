package kpi.kushnir.privacy.neo4j;

import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for accessing Neo4j.
 * Includes native Cypher queries for search and cascade delete (GDPR Art. 17).
 */
@Repository
public interface UserIdentityRepository extends Neo4jRepository<UserIdentityNode, String> {

    /**
     * Pseudonym search by real ID and context (microservice) name.
     */
    @Query("MATCH (u:UserIdentity {realUserId: $realUserId})-[r:HAS_PSEUDONYM {contextName: $contextName}]->(p:Pseudonym) RETURN p.pseudonymValue")
    Optional<String> findPseudonymValueByContext(String realUserId, String contextName);

    /**
     * Translate pseudonym from one microservice to the current context without exposing realUserId to business logic.
     */
    @Query("MATCH (p1:Pseudonym {pseudonymValue: $foreignPseudonym})<-[:HAS_PSEUDONYM]-(u:UserIdentity)-[:HAS_PSEUDONYM {contextName: $targetContext}]->(p2:Pseudonym) RETURN p2.pseudonymValue")
    Optional<String> translatePseudonymToContext(String foreignPseudonym, String targetContext);

    /**
     * Find all pseudonyms by realUserId.
     */
    @Query("MATCH (u:UserIdentity {realUserId: $realUserId})-[:HAS_PSEUDONYM]->(p:Pseudonym) RETURN p.pseudonymValue")
    List<String> findAllPseudonymsByRealUserId(String realUserId);

    /**
     * GDPR Article 17: Deleting a user and all his connections with pseudonyms.
     */
    @Query("MATCH (u:UserIdentity {realUserId: $realUserId}) DETACH DELETE u")
    void permanentlyEraseUserIdentity(String realUserId);
}
