package hello.jdbc.repository;

import com.zaxxer.hikari.HikariDataSource;
import hello.jdbc.connection.ConnectionConst;
import hello.jdbc.domain.Member;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.sql.SQLException;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Slf4j
class MemberRepositoryV1Test {

    MemberRepositoryV1 repository;

    @BeforeEach
    void beforeEach() {
        // 커넥션을 새로 생성함
//        DriverManagerDataSource dataSource = new DriverManagerDataSource(
//                ConnectionConst.URL,
//                ConnectionConst.USERNAME,
//                ConnectionConst.PASSWORD
//        );

        // 커넥션을 재사용함
        HikariDataSource dataSource = new HikariDataSource();
        dataSource.setJdbcUrl(ConnectionConst.URL);
        dataSource.setUsername(ConnectionConst.USERNAME);
        dataSource.setPassword(ConnectionConst.PASSWORD);

        repository = new MemberRepositoryV1(dataSource);
    }

    @Test
    void crud() throws SQLException {
        // insert(save)
        Member member = new Member("memberV1", 10000);
        repository.save(member);

        // select(findById)
        Member foundMember = repository.findById(member.getMemberId());
        log.info("foundMember={}", foundMember);
        assertThat(foundMember).isEqualTo(member);

        // update(update)
        repository.update("memberV1", 20000);
        Member foundMemberAfterUpdate = repository.findById(member.getMemberId());
        assertThat(foundMemberAfterUpdate.getMoney()).isEqualTo(20000);

        // delete(delete)
        repository.delete("memberV1");
        assertThatThrownBy(() -> repository.findById(member.getMemberId()))
                .isInstanceOf(NoSuchElementException.class);
    }
}
