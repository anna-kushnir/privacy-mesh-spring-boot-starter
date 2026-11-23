package kpi.kushnir.privacy.neo4j;

import org.springframework.data.neo4j.core.schema.*;

/**
 * Graph DB Model: Relationship.
 * Indicates for which microservice (context) this pseudonym was generated.
 */
@RelationshipProperties
public class ContextPseudonymRelation {

    @RelationshipId
    private Long id;

    private String contextName;

    @TargetNode
    private PseudonymNode pseudonymNode;

    public ContextPseudonymRelation() {}
    public ContextPseudonymRelation(String contextName, PseudonymNode pseudonymNode) {
        this.contextName = contextName;
        this.pseudonymNode = pseudonymNode;
    }

    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getContextName() {
        return contextName;
    }
    public void setContextName(String contextName) {
        this.contextName = contextName;
    }
    public PseudonymNode getPseudonymNode() {
        return pseudonymNode;
    }
    public void setPseudonymNode(PseudonymNode pseudonymNode) {
        this.pseudonymNode = pseudonymNode;
    }
}
